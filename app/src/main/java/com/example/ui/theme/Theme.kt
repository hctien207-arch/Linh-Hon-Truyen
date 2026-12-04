package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DemLinhColorScheme = darkColorScheme(
    primary = CrimsonAccent,
    onPrimary = ParchmentText,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = ParchmentText,
    secondary = CandleAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = CandleAmberSoft,
    onSecondaryContainer = CandleAmberGlow,
    tertiary = CandleAmberGlow,
    background = ObsidianBg,
    onBackground = ParchmentText,
    surface = CharcoalCard,
    onSurface = ParchmentText,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = MistGray,
    outline = MysticBorder,
    outlineVariant = SubtleBorder
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DemLinhTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DemLinhColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
