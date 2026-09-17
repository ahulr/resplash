package com.codemybrainsout.imageviewer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ColorAccent,
    onPrimary = ColorBlack,
    secondary = ColorAccent,
    onSecondary = ColorBlack,
    tertiary = ColorAccent,
    onTertiary = ColorBlack,
    background = WindowBackground,
    onBackground = ColorWhite,
    surface = CardBackground,
    onSurface = ColorWhite,
    surfaceVariant = ColorPrimary,
    onSurfaceVariant = TextColorLight,
    surfaceDim = WindowBackground,
    surfaceContainerLowest = WindowBackground,
    surfaceContainerLow = CardBackground,
    surfaceContainer = ColorPrimaryDark,
    surfaceContainerHigh = ColorPrimary,
    surfaceContainerHighest = ColorPrimary,
    outline = ColorGrey,
    outlineVariant = IconTint
)

@Composable
fun ResplashTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AppTypography,
        content = content
    )
}