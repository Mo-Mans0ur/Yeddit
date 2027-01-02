
package com.example.yeddit.auth

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import androidx.compose.ui.graphics.Color

object AuthColors {

    // Main authentication background
    val Background get() = themed(Color(0xFFF7F3F2), DarkPalette.Background)

    // Primary button background
    val Primary get() = themed(Color(0xFF7A2340), DarkPalette.Button)

    // Text and icons in the primary color
    val PrimaryText get() = themed(Color(0xFF7A2340), DarkPalette.Accent)

    // Headings of the registration, password and Google screens
    val HeadingText get() = themed(Color(0xFF252326), DarkPalette.Text)

    // Secondary button background
    val Surface get() = themed(Color(0xFFFFFFFF), DarkPalette.Surface)

    // Primary button text
    val OnPrimary = Color(0xFFFFFFFF)

    // Welcome screen footer
    val FooterText get() = themed(Color(0xFF6F6B72), DarkPalette.TextMuted)

    // Supporting descriptions
    val SupportingText get() = themed(Color(0xFF777174), DarkPalette.TextMuted)

    // Figma brand/bordo color
    val BrandBordo get() = themed(Color(0xFF8E2948), DarkPalette.Accent)

    // Language selector background
    val LanguageBackground get() = themed(Color(0xFFFFFFFF), DarkPalette.Surface)

    // Language selector outer border
    val LanguageBorder get() = themed(Color(0xFFE8D9DD), DarkPalette.Line)

    // Selected language background
    val LanguageSelected get() = themed(Color(0xFF7D2243), DarkPalette.Button)

    // Unselected language background
    val LanguageUnselected = Color(0x00FFFFFF)

    // Selected language label
    val LanguageSelectedText = Color(0xFFFFFFFF)

    // Unselected language label
    val LanguageUnselectedText get() = themed(Color(0xFF70283B), DarkPalette.Accent)

    // Secondary button drop shadow
    val ButtonShadow = Color(0xFF000000).copy(
        alpha = 0.25f
    )

    // Authentication headings
    val TitleText get() = themed(Color(0xFF000000), DarkPalette.Text)

    // Input field labels
    val FieldLabel get() = themed(Color(0xFF000000), DarkPalette.Text)

    // Input field background
    val InputBackground get() = themed(Color(0xFFFFFFFF), DarkPalette.Surface)

    // Text entered inside input fields
    val InputText get() = themed(Color(0xFF000000), DarkPalette.Text)

    // Input cursor
    val InputCursor get() = PrimaryText

    // Clickable authentication links
    val LinkText get() = BrandBordo

    // Alternative authentication divider
    val DividerLine get() = themed(Color(0xFF8C8B8B), DarkPalette.TextMuted)

    // Alternative divider text
    val DividerText get() = themed(Color(0xFF000000), DarkPalette.Text)

    // Validation and authentication errors
    val ErrorText get() = themed(Color(0xFFBA1A1A), DarkPalette.Error)

    // Input focus indicator
    val InputFocused get() = PrimaryText

    // Disabled input background
    val InputDisabled get() = themed(Color(0xFFE8D9DD), DarkPalette.SurfaceRaised)
}
