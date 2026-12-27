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

private val LightColors = lightColorScheme(
  primary = LalaOrange,
  onPrimary = Color.White,
  primaryContainer = LalaOrangeSoft,
  onPrimaryContainer = OnLalaOrangeContainer,
  secondary = InkPrimary,
  onSecondary = Color.White,
  secondaryContainer = LightSurfaceVariant,
  onSecondaryContainer = InkPrimary,
  tertiary = TealRoute,
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFCCFBF1),
  onTertiaryContainer = Color(0xFF0F3D39),
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  error = ErrorRed,
  onError = Color.White,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColors = darkColorScheme(
  primary = DarkPrimary,
  onPrimary = DarkOnPrimary,
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = DarkOnPrimaryContainer,
  secondary = Color(0xFFD1D5DB),
  onSecondary = Color(0xFF1A1D21),
  secondaryContainer = DarkSurfaceVariant,
  onSecondaryContainer = DarkOnSurface,
  tertiary = Color(0xFF2DD4BF),
  onTertiary = Color(0xFF042F2E),
  tertiaryContainer = Color(0xFF115E59),
  onTertiaryContainer = Color(0xFFCCFBF1),
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = Color(0xFFF87171),
  onError = Color(0xFF450A0A),
)

private val JaebenezerShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun JaebenezerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColors else LightColors

  MaterialTheme(
    colorScheme = colorScheme,
    typography = JaebenezerTypography,
    shapes = JaebenezerShapes,
    content = content,
  )
}
