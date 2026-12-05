package com.gdgocwidyatama.sukiwalls.theme

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** One transition keeps interactive content mounted while the palette changes. */
@Composable
internal fun animatedColorScheme(target: ColorScheme): ColorScheme {
    val transition = updateTransition(target, label = "themePalette")
    @Composable
    fun role(name: String, value: (ColorScheme) -> androidx.compose.ui.graphics.Color) =
        transition.animateColor(transitionSpec = { tween(320) }, label = name) { value(it) }.value
    return target.copy(
        primary = role("primary") { it.primary }, onPrimary = role("onPrimary") { it.onPrimary },
        primaryContainer = role("primaryContainer") { it.primaryContainer }, onPrimaryContainer = role("onPrimaryContainer") { it.onPrimaryContainer },
        inversePrimary = role("inversePrimary") { it.inversePrimary },
        secondary = role("secondary") { it.secondary }, onSecondary = role("onSecondary") { it.onSecondary },
        secondaryContainer = role("secondaryContainer") { it.secondaryContainer }, onSecondaryContainer = role("onSecondaryContainer") { it.onSecondaryContainer },
        tertiary = role("tertiary") { it.tertiary }, onTertiary = role("onTertiary") { it.onTertiary },
        tertiaryContainer = role("tertiaryContainer") { it.tertiaryContainer }, onTertiaryContainer = role("onTertiaryContainer") { it.onTertiaryContainer },
        background = role("background") { it.background }, onBackground = role("onBackground") { it.onBackground },
        surface = role("surface") { it.surface }, onSurface = role("onSurface") { it.onSurface },
        surfaceVariant = role("surfaceVariant") { it.surfaceVariant }, onSurfaceVariant = role("onSurfaceVariant") { it.onSurfaceVariant },
        surfaceTint = role("surfaceTint") { it.surfaceTint },
        inverseSurface = role("inverseSurface") { it.inverseSurface }, inverseOnSurface = role("inverseOnSurface") { it.inverseOnSurface },
        error = role("error") { it.error }, onError = role("onError") { it.onError },
        errorContainer = role("errorContainer") { it.errorContainer }, onErrorContainer = role("onErrorContainer") { it.onErrorContainer },
        outline = role("outline") { it.outline }, outlineVariant = role("outlineVariant") { it.outlineVariant },
        scrim = role("scrim") { it.scrim },
        surfaceBright = role("surfaceBright") { it.surfaceBright }, surfaceDim = role("surfaceDim") { it.surfaceDim },
        surfaceContainer = role("surfaceContainer") { it.surfaceContainer },
        surfaceContainerLowest = role("surfaceContainerLowest") { it.surfaceContainerLowest },
        surfaceContainerLow = role("surfaceContainerLow") { it.surfaceContainerLow },
        surfaceContainerHigh = role("surfaceContainerHigh") { it.surfaceContainerHigh },
        surfaceContainerHighest = role("surfaceContainerHighest") { it.surfaceContainerHighest },
        primaryFixed = role("primaryFixed") { it.primaryFixed }, primaryFixedDim = role("primaryFixedDim") { it.primaryFixedDim },
        onPrimaryFixed = role("onPrimaryFixed") { it.onPrimaryFixed }, onPrimaryFixedVariant = role("onPrimaryFixedVariant") { it.onPrimaryFixedVariant },
        secondaryFixed = role("secondaryFixed") { it.secondaryFixed }, secondaryFixedDim = role("secondaryFixedDim") { it.secondaryFixedDim },
        onSecondaryFixed = role("onSecondaryFixed") { it.onSecondaryFixed }, onSecondaryFixedVariant = role("onSecondaryFixedVariant") { it.onSecondaryFixedVariant },
        tertiaryFixed = role("tertiaryFixed") { it.tertiaryFixed }, tertiaryFixedDim = role("tertiaryFixedDim") { it.tertiaryFixedDim },
        onTertiaryFixed = role("onTertiaryFixed") { it.onTertiaryFixed }, onTertiaryFixedVariant = role("onTertiaryFixedVariant") { it.onTertiaryFixedVariant },
    )
}
