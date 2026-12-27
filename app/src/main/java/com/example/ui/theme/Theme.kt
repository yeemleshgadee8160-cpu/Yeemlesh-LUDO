package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = LudoRed,
  onPrimary = PureWhite,
  primaryContainer = LudoRedSoft,
  onPrimaryContainer = LudoRedDark,
  secondary = WalnutWood,
  onSecondary = CreamLinen,
  secondaryContainer = SoftOat,
  onSecondaryContainer = EspressoInk,
  tertiary = BrassGold,
  onTertiary = OnAccentDark,
  tertiaryContainer = BrassGoldSoft,
  onTertiaryContainer = EspressoInk,
  background = CreamLinen,
  onBackground = EspressoInk,
  surface = WarmParchment,
  onSurface = EspressoInk,
  surfaceVariant = SoftOat,
  onSurfaceVariant = WarmCocoa,
  surfaceContainerLowest = PureWhite,
  surfaceContainerLow = TileIvory,
  surfaceContainer = WarmParchment,
  surfaceContainerHigh = SoftOat,
  surfaceContainerHighest = TileBorder,
  outline = MutedClay,
  outlineVariant = TileBorder,
)

private val DarkColorScheme = darkColorScheme(
  primary = LudoRedLight,
  onPrimary = EspressoInk,
  primaryContainer = LudoRedDark,
  onPrimaryContainer = LudoRedSoft,
  secondary = BrassGold,
  onSecondary = OnAccentDark,
  secondaryContainer = NightWalnutCard,
  onSecondaryContainer = NightCreamText,
  tertiary = LudoGreenLight,
  onTertiary = OnAccentDark,
  tertiaryContainer = LudoGreenDark,
  onTertiaryContainer = LudoGreenSoft,
  background = NightWalnutBg,
  onBackground = NightCreamText,
  surface = NightWalnutSurface,
  onSurface = NightCreamText,
  surfaceVariant = NightWalnutCard,
  onSurfaceVariant = NightMutedText,
  surfaceContainerLowest = NightWalnutBg,
  surfaceContainerLow = NightWalnutSurface,
  surfaceContainer = NightWalnutCard,
  surfaceContainerHigh = WalnutWood,
  surfaceContainerHighest = BoardFrameLight,
  outline = WarmCocoa,
  outlineVariant = WalnutWood,
)

val LudoShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun LudoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = LudoTypography,
    shapes = LudoShapes,
    content = content,
  )
}
