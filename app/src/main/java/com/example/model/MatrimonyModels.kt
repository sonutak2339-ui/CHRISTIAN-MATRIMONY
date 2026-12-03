package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Denomination(val label: String) {
  CATHOLIC("Catholic"),
  PROTESTANT("Protestant"),
  PENTECOSTAL("Pentecostal"),
  CSI_CNI("CSI / CNI");

  companion object {
    fun fromLabel(raw: String): Denomination =
      entries.firstOrNull { it.label == raw } ?: CATHOLIC
  }
}

enum class MaxAgeOption(val maxAge: Int, val label: String) {
  ANY(99, "कोई सीमा नहीं"),
  UP_TO_25(25, "25 वर्ष तक"),
  UP_TO_28(28, "28 वर्ष तक"),
  UP_TO_32(32, "32 वर्ष तक"),
  UP_TO_36(36, "36 वर्ष तक"),
}

@Keep
@IgnoreExtraProperties
data class MatrimonyProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val age: Long = 25L,
  val denomination: String = Denomination.CATHOLIC.label,
  val church: String = "",
  val baptized: String = "Yes",
  val city: String = "",
  val profession: String = "",
  val about: String = "",
  val verified: Boolean = false,
  val published: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  @get:com.google.firebase.firestore.Exclude
  val starterSample: Boolean
    get() = id.startsWith("starter_")
}

@Keep
@IgnoreExtraProperties
data class SentInterest(
  @DocumentId val id: String = "",
  val targetProfileId: String = "",
  val targetName: String = "",
  val targetDenomination: String = "",
  val targetCity: String = "",
  val targetChurch: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

object StarterProfiles {
  val samples: List<MatrimonyProfile> = listOf(
    MatrimonyProfile(
      id = "starter_rohan",
      userId = "community_featured",
      name = "Rohan Mathew",
      age = 29L,
      denomination = Denomination.CATHOLIC.label,
      church = "Sacred Heart Church",
      baptized = "Yes",
      city = "Kochi",
      profession = "Software Engineer",
      about = "परिवार और आस्था को महत्व देने वाला, शांत स्वभाव का प्रोफेशनल।",
      verified = true,
      published = true,
    ),
    MatrimonyProfile(
      id = "starter_hannah",
      userId = "community_featured",
      name = "Hannah Daniel",
      age = 26L,
      denomination = Denomination.CSI_CNI.label,
      church = "Christ Church Cathedral",
      baptized = "Yes",
      city = "Bengaluru",
      profession = "Architect",
      about = "चर्च यूथ फेलोशिप में सक्रिय; सरल, पारिवारिक और संगीत प्रेमी।",
      verified = true,
      published = true,
    ),
    MatrimonyProfile(
      id = "starter_samuel",
      userId = "community_featured",
      name = "Samuel Joseph",
      age = 31L,
      denomination = Denomination.PENTECOSTAL.label,
      church = "Bethel Worship Centre",
      baptized = "Yes",
      city = "Delhi",
      profession = "Chartered Accountant",
      about = "ईमानदारी और पारिवारिक मूल्यों में विश्वास रखने वाला।",
      verified = false,
      published = true,
    ),
  )
}
