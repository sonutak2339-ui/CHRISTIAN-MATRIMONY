package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Denomination
import com.example.model.MatrimonyProfile

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEditProfileSheet(
  existingProfile: MatrimonyProfile?,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    age: Int,
    denomination: Denomination,
    church: String,
    baptized: String,
    city: String,
    profession: String,
    about: String,
  ) -> Unit,
) {
  BackHandler(enabled = true) { onDismiss() }

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var name by remember(existingProfile) { mutableStateOf(existingProfile?.name.orEmpty()) }
  var ageText by remember(existingProfile) {
    mutableStateOf(existingProfile?.age?.toString().orEmpty())
  }
  var denomination by remember(existingProfile) {
    mutableStateOf(
      existingProfile?.let { Denomination.fromLabel(it.denomination) } ?: Denomination.CATHOLIC
    )
  }
  var church by remember(existingProfile) { mutableStateOf(existingProfile?.church.orEmpty()) }
  var baptized by remember(existingProfile) {
    mutableStateOf(existingProfile?.baptized ?: "Yes")
  }
  var city by remember(existingProfile) { mutableStateOf(existingProfile?.city.orEmpty()) }
  var profession by remember(existingProfile) {
    mutableStateOf(existingProfile?.profession.orEmpty())
  }
  var about by remember(existingProfile) { mutableStateOf(existingProfile?.about.orEmpty()) }
  var validationError by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .imePadding()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (existingProfile == null) {
            stringResource(R.string.create_profile_title)
          } else {
            stringResource(R.string.edit_profile_title)
          },
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_profile_sheet_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close_sheet),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (!validationError.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        ) {
          Text(
            text = validationError.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it.take(80) },
        label = { Text(stringResource(R.string.field_full_name)) },
        placeholder = { Text("जैसे: Miriam Thomas") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_name_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = ageText,
          onValueChange = { input ->
            if (input.all { it.isDigit() } && input.length <= 2) {
              ageText = input
            }
          },
          label = { Text(stringResource(R.string.field_age)) },
          placeholder = { Text("27") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.42f)
            .testTag("profile_age_input"),
        )

        OutlinedTextField(
          value = city,
          onValueChange = { city = it.take(60) },
          label = { Text(stringResource(R.string.field_city)) },
          placeholder = { Text("Bengaluru") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.58f)
            .testTag("profile_city_input"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.filter_denomination),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Denomination.entries.forEach { option ->
          val selected = denomination == option
          FilterChip(
            selected = selected,
            onClick = { denomination = option },
            label = { Text(option.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.testTag("form_denom_${option.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = church,
        onValueChange = { church = it.take(100) },
        label = { Text(stringResource(R.string.field_church)) },
        placeholder = { Text("जैसे: St. Mary's Basilica") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_church_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = profession,
        onValueChange = { profession = it.take(80) },
        label = { Text(stringResource(R.string.field_profession)) },
        placeholder = { Text("जैसे: Nurse / B.Sc") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_profession_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.label_baptism),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Yes", "No").forEach { status ->
          FilterChip(
            selected = baptized == status,
            onClick = { baptized = status },
            label = { Text(status) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.testTag("form_baptized_${status.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = about,
        onValueChange = { about = it.take(500) },
        label = { Text(stringResource(R.string.field_about)) },
        placeholder = { Text("परिवार, आस्था और रुचियों के बारे में लिखें…") },
        minLines = 2,
        maxLines = 4,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("profile_about_input"),
      )

      Spacer(modifier = Modifier.height(20.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          enabled = !isSaving,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.4f)
            .height(50.dp)
            .testTag("cancel_profile_button"),
        ) {
          Text(stringResource(R.string.action_cancel))
        }

        Button(
          onClick = {
            val trimmedName = name.trim()
            val ageInt = ageText.toIntOrNull()
            val trimmedChurch = church.trim()
            val trimmedCity = city.trim()
            val trimmedProfession = profession.trim()
            val trimmedAbout = about.trim()

            validationError = when {
              trimmedName.length < 2 -> "कृपया कम से कम 2 अक्षरों का पूरा नाम दर्ज करें।"
              ageInt == null || ageInt !in 21..75 -> "कृपया 21 से 75 वर्ष के बीच वैध उम्र दर्ज करें।"
              trimmedCity.length < 2 -> "कृपया शहर का नाम दर्ज करें।"
              trimmedChurch.length < 2 -> "कृपया चर्च या पैरिश का नाम दर्ज करें।"
              trimmedProfession.length < 2 -> "कृपया पेशा या शिक्षा दर्ज करें।"
              else -> null
            }

            if (validationError == null && ageInt != null) {
              onSave(
                trimmedName,
                ageInt,
                denomination,
                trimmedChurch,
                baptized,
                trimmedCity,
                trimmedProfession,
                trimmedAbout,
              )
            }
          },
          enabled = !isSaving,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.6f)
            .height(50.dp)
            .testTag("save_profile_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
            )
          } else {
            Text(
              text = if (existingProfile == null) {
                stringResource(R.string.action_save_profile)
              } else {
                stringResource(R.string.action_update_profile)
              },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
