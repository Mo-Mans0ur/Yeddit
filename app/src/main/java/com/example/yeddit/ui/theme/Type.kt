package com.example.yeddit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import com.example.yeddit.campus.ui.Inter
import com.example.yeddit.campus.ui.Manrope

// Figma: Inter in the feed, profile and settings rows, Manrope for the large settings titles
private fun TextStyle.inter() = copy(fontFamily = Inter)
private fun TextStyle.manrope() = copy(fontFamily = Manrope)

val Typography: Typography = Typography().run {
    Typography(
        displayLarge = displayLarge.manrope(),
        displayMedium = displayMedium.manrope(),
        displaySmall = displaySmall.manrope(),
        headlineLarge = headlineLarge.manrope(),
        headlineMedium = headlineMedium.manrope(),
        headlineSmall = headlineSmall.inter(),
        titleLarge = titleLarge.inter(),
        titleMedium = titleMedium.inter(),
        titleSmall = titleSmall.inter(),
        bodyLarge = bodyLarge.inter(),
        bodyMedium = bodyMedium.inter(),
        bodySmall = bodySmall.inter(),
        labelLarge = labelLarge.inter(),
        labelMedium = labelMedium.inter(),
        labelSmall = labelSmall.inter()
    )
}
