package com.example.yeddit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark scheme shared by all parts of the app
val DarkScheme = darkColorScheme(
    primary = DarkPalette.Accent,
    onPrimary = DarkPalette.OnAccent,
    primaryContainer = DarkPalette.Chip,
    onPrimaryContainer = DarkPalette.Accent,
    secondary = DarkPalette.Accent,
    onSecondary = DarkPalette.OnAccent,
    secondaryContainer = DarkPalette.Chip,
    onSecondaryContainer = DarkPalette.Accent,
    tertiary = DarkPalette.Accent,
    onTertiary = DarkPalette.OnAccent,
    background = DarkPalette.Background,
    onBackground = DarkPalette.Text,
    surface = DarkPalette.Surface,
    onSurface = DarkPalette.Text,
    surfaceVariant = DarkPalette.SurfaceRaised,
    onSurfaceVariant = DarkPalette.TextMuted,
    surfaceTint = DarkPalette.Surface,
    surfaceContainerLowest = DarkPalette.Surface,
    surfaceContainerLow = DarkPalette.Surface,
    surfaceContainer = DarkPalette.Surface,
    surfaceContainerHigh = DarkPalette.Surface,
    surfaceContainerHighest = DarkPalette.SurfaceRaised,
    outline = DarkPalette.TextMuted,
    outlineVariant = DarkPalette.Line,
    error = DarkPalette.Error
)

// Fixed light palette. The colors do not follow the wallpaper,
// so the app always looks like the Figma design.
private val LightScheme = lightColorScheme(
    primary = Maroon,
    onPrimary = Color.White,
    primaryContainer = SoftRose,
    onPrimaryContainer = Maroon,
    secondary = Maroon,
    onSecondary = Color.White,
    secondaryContainer = SoftRose,
    onSecondaryContainer = Maroon,
    tertiary = Maroon,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = SoftGrey,
    onSurfaceVariant = MutedText,
    surfaceTint = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = SoftGrey,
    outline = MutedText,
    outlineVariant = OutlineRose
)

@Composable
fun YedditTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (AppTheme.isDark) DarkScheme else LightScheme,
        typography = Typography,
        content = content
    )
}
