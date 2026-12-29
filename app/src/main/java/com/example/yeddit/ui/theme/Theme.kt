package com.example.yeddit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.yeddit.AppAccent
import com.example.yeddit.AppBackground

// One fixed palette for every phone. The colors do not follow the wallpaper
// or dark mode, so the app always looks like the Figma design.
private val YedditColorScheme = lightColorScheme(
    primary = AppAccent,
    onPrimary = Color.White,
    primaryContainer = SoftRose,
    onPrimaryContainer = AppAccent,
    secondary = AppAccent,
    onSecondary = Color.White,
    secondaryContainer = SoftRose,
    onSecondaryContainer = AppAccent,
    tertiary = AppAccent,
    onTertiary = Color.White,
    background = AppBackground,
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
        colorScheme = YedditColorScheme,
        typography = Typography,
        content = content
    )
}
