package com.example.yeddit.ui.theme

import androidx.compose.ui.graphics.Color

// Every dark mode color of the app. To change the look of the dark theme,
// only the values in this file have to be edited.
object DarkPalette {
    val Background = Color(0xFF171113)     // screens
    val Surface = Color(0xFF241A1D)        // cards, input fields, dialogs
    val SurfaceRaised = Color(0xFF32262A)  // disabled fields, number badges, empty photos
    val Line = Color(0xFF3B2B30)           // dividers and borders
    val Text = Color(0xFFF5ECEA)           // titles and body text
    val TextMuted = Color(0xFFB5A3A2)      // dates, descriptions, hints
    val Accent = Color(0xFFF0A9B6)         // icons, links, maroon texts of the light theme
    val OnAccent = Color(0xFF4A0F1D)       // content on top of Accent
    val Button = Color(0xFF8E2A3E)         // filled buttons, badges, initials
    val Chip = Color(0xFF45222B)           // chips and calendar days with an event
    val NavBar = Color(0xFF4B2A32)         // floating bottom bar
    val Success = Color(0xFF7CC79A)
    val Error = Color(0xFFFF8A80)
}

// Picks the color of the current theme. Used inside getters, so screens update
// as soon as the theme is switched.
fun themed(light: Color, dark: Color): Color = if (AppTheme.isDark) dark else light
