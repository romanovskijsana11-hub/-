package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorShiftHighest = androidx.compose.ui.graphics.Color(0xFF233659)

private val AincradDarkColorScheme = darkColorScheme(
    primary = HoloCyan,
    onPrimary = VoidObsidian,
    primaryContainer = HoloCyanDark,
    onPrimaryContainer = TextIce,
    secondary = AincradGold,
    onSecondary = VoidObsidian,
    secondaryContainer = AincradGoldDark,
    onSecondaryContainer = TextIce,
    tertiary = DualBladesPurple,
    onTertiary = VoidObsidian,
    background = VoidObsidian,
    onBackground = TextIce,
    surface = DeepSlate,
    onSurface = TextIce,
    surfaceVariant = GlassPanel,
    onSurfaceVariant = TextMist,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = DeepSlate,
    surfaceContainer = GlassPanel,
    surfaceContainerHigh = GlassPanelElevated,
    surfaceContainerHighest = ColorShiftHighest,
    outline = HoloBorder,
    outlineVariant = HoloBorder.copy(alpha = 0.55f),
    error = HpCrimson,
    onError = TextIce
)

val AincradShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun AincradBladesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AincradDarkColorScheme,
        typography = Typography,
        shapes = AincradShapes,
        content = content
    )
}
