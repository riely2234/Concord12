package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ConcordThemeMode(val label: String) {
    DARK("Dark (Ash)"),
    MIDNIGHT("Midnight (AMOLED)"),
    LIGHT("Light"),
}

val LocalConcordColors = staticCompositionLocalOf { AshConcordColors }

private val AshColorScheme = darkColorScheme(
    primary = Blurple,
    onPrimary = Color.White,
    primaryContainer = BlurpleDark,
    onPrimaryContainer = Color.White,
    secondary = StatusOnline,
    onSecondary = Color.White,
    tertiary = StatusIdle,
    background = AshRail,
    onBackground = AshTextPrimary,
    surface = AshSurface,
    onSurface = AshTextPrimary,
    surfaceVariant = AshSidebar,
    onSurfaceVariant = AshTextSecondary,
    surfaceContainerLowest = AshRail,
    surfaceContainerLow = AshSidebar,
    surfaceContainer = AshSurface,
    surfaceContainerHigh = AshElevated,
    surfaceContainerHighest = AshHover,
    outline = AshDivider,
    outlineVariant = AshDivider,
    error = StatusDnd,
    onError = Color.White,
)

private val MidnightColorScheme = darkColorScheme(
    primary = Blurple,
    onPrimary = Color.White,
    primaryContainer = BlurpleDark,
    onPrimaryContainer = Color.White,
    secondary = StatusOnline,
    onSecondary = Color.White,
    tertiary = StatusIdle,
    background = MidnightRail,
    onBackground = MidnightTextPrimary,
    surface = MidnightSurface,
    onSurface = MidnightTextPrimary,
    surfaceVariant = MidnightSidebar,
    onSurfaceVariant = MidnightTextSecondary,
    surfaceContainerLowest = MidnightRail,
    surfaceContainerLow = MidnightSidebar,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightElevated,
    surfaceContainerHighest = MidnightHover,
    outline = MidnightDivider,
    outlineVariant = MidnightDivider,
    error = StatusDnd,
    onError = Color.White,
)

private val ConcordLightColorScheme = lightColorScheme(
    primary = Blurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E3FF),
    onPrimaryContainer = BlurpleDark,
    secondary = StatusOnline,
    onSecondary = Color.White,
    tertiary = StatusIdle,
    background = LightRail,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSidebar,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSidebar,
    surfaceContainer = LightElevated,
    surfaceContainerHigh = LightHover,
    surfaceContainerHighest = LightDivider,
    outline = LightDivider,
    outlineVariant = LightDivider,
    error = StatusDnd,
    onError = Color.White,
)

val ConcordShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun ConcordTheme(
    themeMode: ConcordThemeMode = ConcordThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val (colorScheme, concordColors) = when (themeMode) {
        ConcordThemeMode.DARK -> AshColorScheme to AshConcordColors
        ConcordThemeMode.MIDNIGHT -> MidnightColorScheme to MidnightConcordColors
        ConcordThemeMode.LIGHT -> ConcordLightColorScheme to LightConcordColors
    }

    CompositionLocalProvider(LocalConcordColors provides concordColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = ConcordShapes,
            content = content,
        )
    }
}
