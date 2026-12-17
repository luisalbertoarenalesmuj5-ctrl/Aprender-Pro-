package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AprendeDarkColorScheme = darkColorScheme(
    primary = RoyalViolet,
    onPrimary = Color.White,
    primaryContainer = VioletContainer,
    onPrimaryContainer = SoftViolet,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = BlueContainer,
    onSecondaryContainer = SoftBlue,
    tertiary = NeonCyan,
    onTertiary = ObsidianBlack,
    tertiaryContainer = Color(0xFF0A2E38),
    onTertiaryContainer = Color(0xFFB3F7FF),
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = NightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = NightSurface,
    surfaceContainer = ElevatedSurface,
    surfaceContainerHigh = CardSurfaceHigh,
    outline = GlassBorder,
    outlineVariant = Color(0xFF1F2440),
    error = CoralError,
    onError = Color.White
)

private val AprendeLightColorScheme = lightColorScheme(
    primary = DeepViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = DeepViolet,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFD0D5EB),
    error = CoralError,
    onError = Color.White
)

val AprendeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AprendeProTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AprendeDarkColorScheme else AprendeLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AprendeTypography,
        shapes = AprendeShapes,
        content = content
    )
}
