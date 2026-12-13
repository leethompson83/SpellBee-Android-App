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
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = SkyBlueDark,
    secondary = HoneyGold,
    onSecondary = Color.White,
    secondaryContainer = HoneyContainer,
    onSecondaryContainer = HoneyDark,
    tertiary = PlumParent,
    onTertiary = Color.White,
    tertiaryContainer = PlumContainer,
    onTertiaryContainer = PlumDark,
    background = CreamPaper,
    onBackground = InkDark,
    surface = WarmCard,
    onSurface = InkDark,
    surfaceVariant = SoftButter,
    onSurfaceVariant = InkMuted,
    outline = SandOutline,
    outlineVariant = Color(0xFFF2E8D5),
    error = CoralTryAgain,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = CoralDark
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueNight,
    onPrimary = Color(0xFF0A255E),
    primaryContainer = Color(0xFF1D3A7A),
    onPrimaryContainer = SkyBlueLight,
    secondary = HoneyNight,
    onSecondary = Color(0xFF452400),
    secondaryContainer = Color(0xFF5A3706),
    onSecondaryContainer = HoneyContainer,
    tertiary = Color(0xFFA5B4FC),
    onTertiary = PlumDark,
    tertiaryContainer = Color(0xFF312E81),
    onTertiaryContainer = PlumContainer,
    background = TwilightBg,
    onBackground = InkLight,
    surface = TwilightSurface,
    onSurface = InkLight,
    surfaceVariant = TwilightSurfaceHigh,
    onSurfaceVariant = InkLightMuted,
    outline = TwilightOutline,
    outlineVariant = Color(0xFF2A3654),
    error = CoralNight,
    onError = CoralDark,
    errorContainer = Color(0xFF6B142C),
    onErrorContainer = CoralContainer
)

val SpellBeeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SpellBeeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SpellBeeShapes,
        content = content
    )
}
