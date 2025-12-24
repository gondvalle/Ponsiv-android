package com.ponsiv.ui.components.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColors = lightColorScheme(
    primary = PonsivColors.primary,
    secondary = PonsivColors.accent,
    background = PonsivColors.backgroundLight,
    surface = PonsivColors.surfaceLight,
    onSurface = PonsivColors.primaryText,
    onPrimary = PonsivColors.surfaceLight,
    onSecondary = PonsivColors.surfaceLight
)

private val DarkColors = darkColorScheme(
    primary = PonsivColors.surfaceDark,
    secondary = PonsivColors.accent,
    background = PonsivColors.backgroundDark,
    surface = PonsivColors.surfaceDark,
    onSurface = PonsivColors.surfaceLight,
    onPrimary = PonsivColors.surfaceLight,
    onSecondary = PonsivColors.surfaceLight
)

@Composable
fun PonsivTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) DarkColors else LightColors
    val spacing = Spacing()

    CompositionLocalProvider(LocalSpacing provides spacing) {
        MaterialTheme(
            colorScheme = colors,
            typography = PonsivTypography,
            content = content
        )
    }
}
