package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UpadhiDarkColorScheme = darkColorScheme(
    primary = YellowPrimary,
    onPrimary = OnYellowDark,
    primaryContainer = YellowMuted,
    onPrimaryContainer = YellowBright,
    secondary = AccentSky,
    onSecondary = DeepBlack,
    secondaryContainer = NavyElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentEmerald,
    onTertiary = DeepBlack,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = NavyBorder,
    outlineVariant = NavyElevated,
    error = StatusError,
    onError = TextPrimary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UpadhiUttarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UpadhiDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
