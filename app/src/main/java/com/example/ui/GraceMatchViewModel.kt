package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GraceMatchRepository
import com.example.model.Denomination
import com.example.model.MatrimonyProfile
import com.example.model.MaxAgeOption
import com.example.model.SentInterest
import com.example.model.StarterProfiles
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileFilters(
  val denomination: Denomination? = null,
  val cityQuery: String = "",
  val maxAge: MaxAgeOption = MaxAgeOption.ANY,
)

class GraceMatchViewModel(
  private val repository: GraceMatchRepository,
  val currentUserId: String,
) : ViewModel() {

  private val _filters = MutableStateFlow(ProfileFilters())
  val filters: StateFlow<ProfileFilters> = _filters.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _feedbackMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val feedbackMessage = _feedbackMessage.asSharedFlow()

  val communityProfilesState: StateFlow<UiState<List<MatrimonyProfile>>> =
    repository.observeCommunityProfiles()
      .map<List<MatrimonyProfile>, UiState<List<MatrimonyProfile>>> { remoteProfiles ->
        UiState.Success(remoteProfiles + StarterProfiles.samples)
      }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing community profiles", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load profiles"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val filteredProfilesState: StateFlow<UiState<List<MatrimonyProfile>>> =
    combine(communityProfilesState, _filters) { state, filter ->
      when (state) {
        is UiState.Loading -> UiState.Loading
        is UiState.Error -> state
        is UiState.Success -> {
          val query = filter.cityQuery.trim().lowercase()
          val filtered = state.data.filter { profile ->
            val matchDenom = filter.denomination == null || profile.denomination == filter.denomination.label
            val matchCity = query.isEmpty() || profile.city.lowercase().contains(query)
            val matchAge = profile.age <= filter.maxAge.maxAge
            matchDenom && matchCity && matchAge
          }
          UiState.Success(filtered)
        }
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  val sentInterestsState: StateFlow<UiState<List<SentInterest>>> =
    repository.observeSentInterests(currentUserId)
      .map<List<SentInterest>, UiState<List<SentInterest>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing sent interests", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load sent interests"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val sentProfileIds: StateFlow<Set<String>> =
    sentInterestsState.map { state ->
      when (state) {
        is UiState.Success -> state.data.map { it.targetProfileId }.toSet()
        else -> emptySet()
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptySet(),
    )

  fun setDenominationFilter(denomination: Denomination?) {
    _filters.value = _filters.value.copy(denomination = denomination)
  }

  fun setCityFilter(cityQuery: String) {
    _filters.value = _filters.value.copy(cityQuery = cityQuery)
  }

  fun setMaxAgeFilter(option: MaxAgeOption) {
    _filters.value = _filters.value.copy(maxAge = option)
  }

  fun resetFilters() {
    _filters.value = ProfileFilters()
  }

  fun toggleInterest(profile: MatrimonyProfile) {
    val currentlySent = sentProfileIds.value.contains(profile.id)
    viewModelScope.launch {
      val result = repository.toggleInterest(profile, currentlySent)
      result.fold(
        onSuccess = {
          val msg = if (currentlySent) {
            "${profile.name} से रुचि वापस ली गई"
          } else {
            "${profile.name} को रुचि भेजी गई ✓"
          }
          _feedbackMessage.tryEmit(msg)
        },
        onFailure = { error ->
          _feedbackMessage.tryEmit(error.localizedMessage ?: "रुचि अपडेट करने में समस्या आई")
        },
      )
    }
  }

  fun saveProfile(
    editingProfileId: String?,
    name: String,
    age: Int,
    denomination: Denomination,
    church: String,
    baptized: String,
    city: String,
    profession: String,
    about: String,
    onSaved: () -> Unit,
  ) {
    if (_isSaving.value) return
    _isSaving.value = true
    viewModelScope.launch {
      val result = if (editingProfileId == null) {
        repository.createProfile(
          name = name,
          age = age,
          denomination = denomination,
          church = church,
          baptized = baptized,
          city = city,
          profession = profession,
          about = about,
        )
      } else {
        repository.updateProfile(
          profileId = editingProfileId,
          name = name,
          age = age,
          denomination = denomination,
          church = church,
          baptized = baptized,
          city = city,
          profession = profession,
          about = about,
        )
      }
      _isSaving.value = false
      result.fold(
        onSuccess = {
          _feedbackMessage.tryEmit(
            if (editingProfileId == null) "प्रोफ़ाइल सफलतापूर्वक सेव हुई ✓"
            else "प्रोफ़ाइल अपडेट की गई ✓"
          )
          onSaved()
        },
        onFailure = { error ->
          _feedbackMessage.tryEmit(error.localizedMessage ?: "प्रोफ़ाइल सेव करने में त्रुटि")
        },
      )
    }
  }

  fun deleteProfile(profile: MatrimonyProfile) {
    viewModelScope.launch {
      val result = repository.deleteProfile(profile.id)
      result.fold(
        onSuccess = {
          _feedbackMessage.tryEmit("${profile.name} की प्रोफ़ाइल हटाई गई")
        },
        onFailure = { error ->
          _feedbackMessage.tryEmit(error.localizedMessage ?: "प्रोफ़ाइल हटाने में त्रुटि")
        },
      )
    }
  }

  private companion object {
    const val TAG = "GraceMatchVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
