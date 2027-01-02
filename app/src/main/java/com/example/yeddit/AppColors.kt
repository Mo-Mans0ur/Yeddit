package com.example.yeddit

import androidx.compose.ui.graphics.Color
import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed

val AppBackground get() = themed(Color(0xFFF7F3F2), DarkPalette.Background)
val AppSurface get() = themed(Color.White, DarkPalette.Surface)
val AppAccent get() = themed(Color(0xFF721E2B), DarkPalette.Accent)       // texts, icons, borders
val AppButton get() = themed(Color(0xFF721E2B), DarkPalette.Button)       // filled areas with white text
val AppSoftAccent get() = themed(Color(0xFFE8D5D8), DarkPalette.Chip)     // behind the person icon

// Round back button of the settings, search, saved and notification pages
val BackButtonRed = Color(0xFF710313)
val BackButtonArrow = Color(0xFFFFC0D1)
