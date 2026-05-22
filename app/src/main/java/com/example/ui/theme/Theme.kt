package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
  primary = ForestGreen,
  onPrimary = Color.White,
  primaryContainer = PrimaryContainerColor,
  onPrimaryContainer = ForestGreen,
  secondary = ForestGreen,
  onSecondary = Color.White,
  tertiary = WarmSand,
  onTertiary = DarkText,
  background = OffWhite,
  onBackground = DarkText,
  surface = CardWhite,
  onSurface = DarkText,
  surfaceVariant = OffWhiteSurfaceVariant,
  onSurfaceVariant = NeutralText,
  error = DangerRed,
  onError = Color.White,
  outline = BorderGrey
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF68B285),
  onPrimary = Color(0xFF144028),
  primaryContainer = Color(0xFF1D5C3A),
  onPrimaryContainer = Color(0xFFE2EFE5),
  secondary = Color(0xFF68B285),
  onSecondary = Color(0xFF144028),
  tertiary = Color(0xFF4A4438),
  onTertiary = Color(0xFFFAFAF8),
  background = Color(0xFF121412),
  onBackground = Color(0xFFFAFAF8),
  surface = Color(0xFF1A1D1A),
  onSurface = Color(0xFFFAFAF8),
  surfaceVariant = Color(0xFF262C27),
  onSurfaceVariant = Color(0xFFC0C9C0),
  error = Color(0xFFCF6679),
  onError = Color.Black,
  outline = Color(0xFF3E4540)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Keeping brand colors primary, so default to false
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
