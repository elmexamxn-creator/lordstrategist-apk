package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LordStrategistColorScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = CosmicNavy,
    primaryContainer = CardCharcoalElevated,
    onPrimaryContainer = TextPrimary,
    secondary = DefenderBlue,
    onSecondary = TextPrimary,
    secondaryContainer = DefenderBlueDim,
    onSecondaryContainer = TextPrimary,
    tertiary = AttackerCoral,
    onTertiary = TextPrimary,
    tertiaryContainer = AttackerCoralDim,
    onTertiaryContainer = TextPrimary,
    background = CosmicNavy,
    onBackground = TextPrimary,
    surface = CardCharcoal,
    onSurface = TextPrimary,
    surfaceVariant = CardCharcoalElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = DividerGold,
    error = ErrorRed,
    onError = InputBlack
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun LordStrategistTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LordStrategistColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
