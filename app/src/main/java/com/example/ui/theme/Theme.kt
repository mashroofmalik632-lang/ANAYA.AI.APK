package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AnayaDarkColorScheme = darkColorScheme(
    primary = CyanPulse,
    onPrimary = ObsidianBase,
    primaryContainer = CyanMuted,
    onPrimaryContainer = CyanPulse,
    secondary = RoseGold,
    onSecondary = ObsidianBase,
    secondaryContainer = RoseGoldDeep,
    onSecondaryContainer = RoseGold,
    tertiary = ElectricViolet,
    onTertiary = ObsidianBase,
    tertiaryContainer = VioletDeep,
    onTertiaryContainer = ElectricViolet,
    background = ObsidianBase,
    onBackground = AlabasterText,
    surface = MidnightSurface,
    onSurface = AlabasterText,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = LavenderMuted,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightElevated,
    surfaceContainerHigh = MidnightHighest,
    outline = SlateBorder,
    error = CoralError,
    onError = ObsidianBase,
    errorContainer = CoralErrorContainer,
    onErrorContainer = CoralError,
)

private val AnayaLightColorScheme = lightColorScheme(
    primary = TealAccentLight,
    onPrimary = PearlSurface,
    primaryContainer = CyanPulse.copy(alpha = 0.22f),
    onPrimaryContainer = DeepIndigoInk,
    secondary = RoseAccentLight,
    onSecondary = PearlSurface,
    secondaryContainer = RoseGold.copy(alpha = 0.28f),
    onSecondaryContainer = DeepIndigoInk,
    tertiary = ElectricViolet,
    onTertiary = PearlSurface,
    background = PearlBase,
    onBackground = DeepIndigoInk,
    surface = PearlSurface,
    onSurface = DeepIndigoInk,
    surfaceVariant = PearlVariant,
    onSurfaceVariant = DeepIndigoInk.copy(alpha = 0.72f),
    outline = DeepIndigoInk.copy(alpha = 0.2f),
    error = CoralError,
    onError = PearlSurface,
)

val AnayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AnayaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AnayaDarkColorScheme else AnayaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AnayaShapes,
        content = content
    )
}
