package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Denomination
import com.example.model.MatrimonyProfile
import com.example.model.SentInterest
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GraceMatchRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeCommunityProfiles(): Flow<List<MatrimonyProfile>> = flow {
    val uid = requireUserId()
    val path = "profiles"
    emitAll(
      db.collection(path)
        .whereEqualTo("published", true)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(MatrimonyProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeSentInterests(userId: String): Flow<List<SentInterest>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch while observing interests." }
    val path = "users/$userId/interests"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("interests")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(SentInterest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun createProfile(
    name: String,
    age: Int,
    denomination: Denomination,
    church: String,
    baptized: String,
    city: String,
    profession: String,
    about: String,
  ): Result<Unit> {
    var docPath = "profiles"
    return try {
      val uid = requireUserId()
      val trimmedName = name.trim()
      val trimmedChurch = church.trim()
      val trimmedCity = city.trim()
      val trimmedProfession = profession.trim()
      val trimmedAbout = about.trim().ifEmpty { "नई जोड़ी गई कम्युनिटी प्रोफ़ाइल।" }

      validateProfileInputs(
        name = trimmedName,
        age = age,
        church = trimmedChurch,
        baptized = baptized,
        city = trimmedCity,
        profession = trimmedProfession,
        about = trimmedAbout,
      )

      val docRef = db.collection("profiles").document()
      docPath = docRef.path
      val payload = mapOf(
        "userId" to uid,
        "name" to trimmedName,
        "age" to age.toLong(),
        "denomination" to denomination.label,
        "church" to trimmedChurch,
        "baptized" to baptized,
        "city" to trimmedCity,
        "profession" to trimmedProfession,
        "about" to trimmedAbout,
        "verified" to false,
        "published" to true,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateProfile(
    profileId: String,
    name: String,
    age: Int,
    denomination: Denomination,
    church: String,
    baptized: String,
    city: String,
    profession: String,
    about: String,
  ): Result<Unit> {
    var docPath = "profiles/$profileId"
    return try {
      requireUserId()
      require(profileId.isNotBlank()) { "Profile ID must not be blank for update." }

      val trimmedName = name.trim()
      val trimmedChurch = church.trim()
      val trimmedCity = city.trim()
      val trimmedProfession = profession.trim()
      val trimmedAbout = about.trim()

      validateProfileInputs(
        name = trimmedName,
        age = age,
        church = trimmedChurch,
        baptized = baptized,
        city = trimmedCity,
        profession = trimmedProfession,
        about = trimmedAbout,
      )

      val docRef = db.collection("profiles").document(profileId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "name" to trimmedName,
          "age" to age.toLong(),
          "denomination" to denomination.label,
          "church" to trimmedChurch,
          "baptized" to baptized,
          "city" to trimmedCity,
          "profession" to trimmedProfession,
          "about" to trimmedAbout,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteProfile(profileId: String): Result<Unit> {
    val docPath = "profiles/$profileId"
    return try {
      requireUserId()
      require(profileId.isNotBlank()) { "Profile ID must not be blank for delete." }
      db.collection("profiles").document(profileId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleInterest(
    profile: MatrimonyProfile,
    currentlySent: Boolean,
  ): Result<Unit> {
    val uidOrFallback = auth.currentUser?.uid ?: "unauthenticated"
    val docPath = "users/$uidOrFallback/interests/${profile.id}"
    return try {
      val uid = requireUserId()
      require(profile.id.isNotBlank()) { "Target profile ID must not be blank." }
      val interestRef = db.collection("users")
        .document(uid)
        .collection("interests")
        .document(profile.id)

      if (currentlySent) {
        interestRef.delete().await()
      } else {
        val payload = mapOf(
          "targetProfileId" to profile.id,
          "targetName" to profile.name.take(80),
          "targetDenomination" to profile.denomination.take(40),
          "targetCity" to profile.city.take(60),
          "targetChurch" to profile.church.take(100),
          "createdAt" to FieldValue.serverTimestamp(),
        )
        interestRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val op = if (currentlySent) OperationType.DELETE else OperationType.CREATE
      handleFirestoreError(e, op, docPath)
      Result.failure(e)
    }
  }

  private fun validateProfileInputs(
    name: String,
    age: Int,
    church: String,
    baptized: String,
    city: String,
    profession: String,
    about: String,
  ) {
    require(name.length in 2..80) { "नाम 2 से 80 अक्षरों के बीच होना चाहिए।" }
    require(age in 21..75) { "उम्र 21 से 75 वर्ष के बीच होनी चाहिए।" }
    require(church.length in 2..100) { "चर्च का नाम 2 से 100 अक्षरों के बीच होना चाहिए।" }
    require(baptized in setOf("Yes", "No")) { "Baptism स्थिति Yes या No होनी चाहिए।" }
    require(city.length in 2..60) { "शहर का नाम 2 से 60 अक्षरों के बीच होना चाहिए।" }
    require(profession.length in 2..80) { "पेशा 2 से 80 अक्षरों के बीच होना चाहिए।" }
    require(about.length <= 500) { "परिचय 500 अक्षरों से कम होना चाहिए।" }
  }
}
