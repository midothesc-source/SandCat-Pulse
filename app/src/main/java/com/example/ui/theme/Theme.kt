package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemePreset

val LocalSandcatColors = staticCompositionLocalOf { BlackGoldExtendedColors }

val SandcatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
private fun animateColor(targetValue: Color): Color {
    return animateColorAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 240),
        label = "theme_color",
    ).value
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme {
    return target.copy(
        primary = animateColor(target.primary),
        onPrimary = animateColor(target.onPrimary),
        primaryContainer = animateColor(target.primaryContainer),
        onPrimaryContainer = animateColor(target.onPrimaryContainer),
        secondary = animateColor(target.secondary),
        onSecondary = animateColor(target.onSecondary),
        secondaryContainer = animateColor(target.secondaryContainer),
        onSecondaryContainer = animateColor(target.onSecondaryContainer),
        tertiary = animateColor(target.tertiary),
        onTertiary = animateColor(target.onTertiary),
        background = animateColor(target.background),
        onBackground = animateColor(target.onBackground),
        surface = animateColor(target.surface),
        onSurface = animateColor(target.onSurface),
        surfaceVariant = animateColor(target.surfaceVariant),
        onSurfaceVariant = animateColor(target.onSurfaceVariant),
        surfaceContainerLowest = animateColor(target.surfaceContainerLowest),
        surfaceContainerLow = animateColor(target.surfaceContainerLow),
        surfaceContainer = animateColor(target.surfaceContainer),
        surfaceContainerHigh = animateColor(target.surfaceContainerHigh),
        surfaceContainerHighest = animateColor(target.surfaceContainerHighest),
        outline = animateColor(target.outline),
        outlineVariant = animateColor(target.outlineVariant),
    )
}

@Composable
fun SandcatTrainerTheme(
    themePreset: ThemePreset = ThemePreset.BLACK_GOLD,
    content: @Composable () -> Unit,
) {
    val targetScheme = when (themePreset) {
        ThemePreset.BLACK_GOLD -> BlackGoldColorScheme
        ThemePreset.DESERT_PARCHMENT -> DesertParchmentColorScheme
        ThemePreset.SLATE_NIGHT -> SlateNightColorScheme
    }

    val targetExtended = when (themePreset) {
        ThemePreset.BLACK_GOLD -> BlackGoldExtendedColors
        ThemePreset.DESERT_PARCHMENT -> DesertParchmentExtendedColors
        ThemePreset.SLATE_NIGHT -> SlateNightExtendedColors
    }

    val animatedExtended = targetExtended.copy(
        cardBorder = animateColor(targetExtended.cardBorder),
        accentBorder = animateColor(targetExtended.accentBorder),
        heroGradientStart = animateColor(targetExtended.heroGradientStart),
        heroGradientEnd = animateColor(targetExtended.heroGradientEnd),
        statXpTint = animateColor(targetExtended.statXpTint),
        statStreakTint = animateColor(targetExtended.statStreakTint),
        statAccuracyTint = animateColor(targetExtended.statAccuracyTint),
        navBarBackground = animateColor(targetExtended.navBarBackground),
        successBg = animateColor(targetExtended.successBg),
        successAccent = animateColor(targetExtended.successAccent),
        dangerBg = animateColor(targetExtended.dangerBg),
        dangerAccent = animateColor(targetExtended.dangerAccent),
        urgencyBg = animateColor(targetExtended.urgencyBg),
        urgencyAccent = animateColor(targetExtended.urgencyAccent),
    )

    CompositionLocalProvider(LocalSandcatColors provides animatedExtended) {
        MaterialTheme(
            colorScheme = animatedColorScheme(targetScheme),
            typography = SandcatTypography,
            shapes = SandcatShapes,
            content = content,
        )
    }
}

object SandcatTheme {
    val extended: SandcatExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSandcatColors.current
}
