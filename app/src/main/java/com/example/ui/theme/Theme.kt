package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = IndigoDeep,
  onPrimary = Color.White,
  primaryContainer = IndigoSoft,
  onPrimaryContainer = IndigoDeep,
  secondary = GoldWarm,
  onSecondary = IndigoDeep,
  secondaryContainer = GoldContainer,
  onSecondaryContainer = GoldOnContainer,
  tertiary = EmeraldVerified,
  onTertiary = Color.White,
  tertiaryContainer = EmeraldContainer,
  onTertiaryContainer = EmeraldVerified,
  background = SanctuaryIvory,
  onBackground = InkPrimary,
  surface = CardWhite,
  onSurface = InkPrimary,
  surfaceVariant = SanctuaryParchment,
  onSurfaceVariant = InkSecondary,
  outline = BorderWarm,
  error = ErrorRed,
  onError = Color.White,
  errorContainer = ErrorContainerLight,
  onErrorContainer = ErrorRed,
)

private val DarkColorScheme = darkColorScheme(
  primary = GoldBright,
  onPrimary = IndigoDeep,
  primaryContainer = IndigoVibrant,
  onPrimaryContainer = Color.White,
  secondary = GoldWarm,
  onSecondary = IndigoDeep,
  secondaryContainer = DarkSurfaceVariant,
  onSecondaryContainer = GoldBright,
  tertiary = DarkEmeraldText,
  onTertiary = DarkCanvas,
  tertiaryContainer = DarkEmeraldContainer,
  onTertiaryContainer = DarkEmeraldText,
  background = DarkCanvas,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextSecondary,
  outline = DarkBorder,
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF450A0A),
  errorContainer = Color(0xFF7F1D1D),
  onErrorContainer = Color(0xFFFEE2E2),
)

val GraceMatchShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GraceMatchTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
    typography = GraceMatchTypography,
    shapes = GraceMatchShapes,
    content = content,
  )
}
