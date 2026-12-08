
package com.example.yeddit.auth

import androidx.compose.ui.graphics.Color

object AuthColors {

    // Main authentication background
    val Background = Color(0xFFF8F3F3)

    // Primary button background
    val Primary = Color(0xFF7A2340)

    // Secondary button background
    val Surface = Color(0xFFFFFFFF)

    // Primary button text
    val OnPrimary = Color(0xFFFFFFFF)

    // Welcome screen footer
    val FooterText = Color(0xFF6F6B72)

    // Supporting descriptions
    val SupportingText = Color(0xFF777174)

    // Figma brand/bordo color
    val BrandBordo = Color(0xFF8E2948)

    // Language selector background
    val LanguageBackground = Color(0xFFFFFFFF)

    // Language selector outer border
    val LanguageBorder = Color(0xFFE8D9DD)

    // Selected language background
    val LanguageSelected = Color(0xFF7D2243)

    // Unselected language background
    val LanguageUnselected = Color(0x00FFFFFF)

    // Selected language label
    val LanguageSelectedText = Color(0xFFFFFFFF)

    // Unselected language label
    val LanguageUnselectedText = Color(0xFF70283B)

    // Secondary button drop shadow
    val ButtonShadow = Color(0xFF000000).copy(
        alpha = 0.25f
    )

    // Authentication headings
    val TitleText = Color(0xFF000000)

    // Input field labels
    val FieldLabel = Color(0xFF000000)

    // Input field background
    val InputBackground = Color(0xFFFFFFFF)

    // Text entered inside input fields
    val InputText = Color(0xFF000000)

    // Input cursor
    val InputCursor = Primary

    // Clickable authentication links
    val LinkText = BrandBordo

    // Alternative authentication divider
    val DividerLine = Color(0xFF8C8B8B)

    // Alternative divider text
    val DividerText = Color(0xFF000000)

    // Validation and authentication errors
    val ErrorText = Color(0xFFBA1A1A)

    // Input focus indicator
    val InputFocused = Primary

    // Disabled input background
    val InputDisabled = Color(0xFFE8D9DD)
}
