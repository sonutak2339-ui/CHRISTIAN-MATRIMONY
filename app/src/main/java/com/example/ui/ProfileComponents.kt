package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MatrimonyProfile
import com.example.model.SentInterest

@Composable
fun ProfileCard(
  profile: MatrimonyProfile,
  isInterestSent: Boolean,
  isOwnProfile: Boolean,
  onCardClick: () -> Unit,
  onToggleInterest: () -> Unit,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val buttonColor by animateColorAsState(
    targetValue = if (isInterestSent) {
      MaterialTheme.colorScheme.tertiary
    } else {
      MaterialTheme.colorScheme.primary
    },
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "interest_button_color",
  )

  Card(
    onClick = onCardClick,
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("profile_card_${profile.id}"),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          ProfileMonogramAvatar(name = profile.name, verified = profile.verified)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "${profile.name}, ${profile.age}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${profile.denomination} • ${profile.city}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))
        VerificationPill(verified = profile.verified)
      }

      if (isOwnProfile) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = stringResource(R.string.your_profile_tag),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      ProfileInfoRow(
        icon = Icons.Outlined.Church,
        label = stringResource(R.string.label_church),
        value = profile.church,
      )
      Spacer(modifier = Modifier.height(6.dp))
      ProfileInfoRow(
        icon = Icons.Outlined.WorkOutline,
        label = stringResource(R.string.label_profession),
        value = profile.profession,
      )
      Spacer(modifier = Modifier.height(6.dp))
      ProfileInfoRow(
        icon = Icons.Outlined.WaterDrop,
        label = stringResource(R.string.label_baptism),
        value = profile.baptized,
      )

      if (profile.about.isNotBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "“${profile.about}”",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onToggleInterest,
          colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = if (isInterestSent) {
              MaterialTheme.colorScheme.onTertiary
            } else {
              MaterialTheme.colorScheme.onPrimary
            },
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("send_interest_button_${profile.id}"),
        ) {
          Icon(
            imageVector = if (isInterestSent) Icons.Rounded.Check else Icons.Rounded.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isInterestSent) {
              stringResource(R.string.interest_sent_action)
            } else {
              stringResource(R.string.send_interest)
            },
            style = MaterialTheme.typography.labelLarge,
          )
        }

        if (isOwnProfile) {
          IconButton(
            onClick = onEditClick,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("edit_profile_button_${profile.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = stringResource(R.string.cd_edit_profile),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onDeleteClick,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("delete_profile_button_${profile.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Delete,
              contentDescription = stringResource(R.string.cd_delete_profile),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ProfileMonogramAvatar(
  name: String,
  verified: Boolean,
  modifier: Modifier = Modifier,
) {
  val initials = name
    .trim()
    .split(" ")
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString("") { it.first().uppercase() }
    .ifEmpty { "G" }

  Box(
    modifier = modifier
      .size(46.dp)
      .clip(CircleShape)
      .background(
        Brush.linearGradient(
          colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
          )
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onPrimary,
    )
  }
}

@Composable
fun VerificationPill(verified: Boolean) {
  Surface(
    color = if (verified) {
      MaterialTheme.colorScheme.tertiaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceVariant
    },
    shape = RoundedCornerShape(50),
    border = if (verified) {
      BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
    } else {
      null
    },
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
      if (verified) {
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
      }
      Text(
        text = if (verified) {
          stringResource(R.string.verified_badge)
        } else {
          stringResource(R.string.pending_badge)
        },
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (verified) {
          MaterialTheme.colorScheme.onTertiaryContainer
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      )
    }
  }
}

@Composable
fun ProfileInfoRow(
  icon: ImageVector,
  label: String,
  value: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = "$label: ",
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun SentInterestCard(
  interest: SentInterest,
  onWithdraw: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier
      .fillMaxWidth()
      .testTag("interest_card_${interest.targetProfileId}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.tertiaryContainer,
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Favorite,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = interest.targetName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${interest.targetDenomination} • ${interest.targetCity}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = interest.targetChurch,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      OutlinedButton(
        onClick = onWithdraw,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .height(48.dp)
          .testTag("withdraw_interest_button_${interest.targetProfileId}"),
      ) {
        Text(
          text = stringResource(R.string.withdraw_interest),
          style = MaterialTheme.typography.labelMedium,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailSheet(
  profile: MatrimonyProfile,
  isInterestSent: Boolean,
  onDismiss: () -> Unit,
  onToggleInterest: () -> Unit,
) {
  BackHandler(enabled = true) { onDismiss() }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          ProfileMonogramAvatar(name = profile.name, verified = profile.verified)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "${profile.name}, ${profile.age}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = profile.denomination,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_detail_sheet_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close_sheet),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      VerificationPill(verified = profile.verified)
      Spacer(modifier = Modifier.height(18.dp))

      ProfileInfoRow(
        icon = Icons.Outlined.LocationOn,
        label = stringResource(R.string.field_city),
        value = profile.city,
      )
      Spacer(modifier = Modifier.height(10.dp))
      ProfileInfoRow(
        icon = Icons.Outlined.Church,
        label = stringResource(R.string.label_church),
        value = profile.church,
      )
      Spacer(modifier = Modifier.height(10.dp))
      ProfileInfoRow(
        icon = Icons.Outlined.WorkOutline,
        label = stringResource(R.string.label_profession),
        value = profile.profession,
      )
      Spacer(modifier = Modifier.height(10.dp))
      ProfileInfoRow(
        icon = Icons.Outlined.WaterDrop,
        label = stringResource(R.string.label_baptism),
        value = profile.baptized,
      )

      if (profile.about.isNotBlank()) {
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "“${profile.about}”",
            style = MaterialTheme.typography.bodyLarge,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = onToggleInterest,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isInterestSent) {
            MaterialTheme.colorScheme.tertiary
          } else {
            MaterialTheme.colorScheme.primary
          },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("detail_send_interest_button"),
      ) {
        Icon(
          imageVector = if (isInterestSent) Icons.Rounded.Check else Icons.Rounded.FavoriteBorder,
          contentDescription = null,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (isInterestSent) {
            stringResource(R.string.interest_sent_action)
          } else {
            stringResource(R.string.send_interest)
          },
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
