
package com.example.yeddit.auth

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.yeddit.R

object AuthTypography {

    // Hanken Grotesk font family
    val HankenGrotesk = FontFamily(
        Font(
            R.font.hanken_grotesk_extralight,
            FontWeight.ExtraLight
        ),
        Font(
            R.font.hanken_grotesk_regular,
            FontWeight.Normal
        ),
        Font(
            R.font.hanken_grotesk_medium,
            FontWeight.Medium
        ),
        Font(
            R.font.hanken_grotesk_semibold,
            FontWeight.SemiBold
        ),
        Font(
            R.font.hanken_grotesk_bold,
            FontWeight.Bold
        ),
        Font(
            R.font.hanken_grotesk_extrabold,
            FontWeight.ExtraBold
        )
    )

    // Manrope font family
    val Manrope = FontFamily(
        Font(
            R.font.manrope_regular,
            FontWeight.Normal
        ),
        Font(
            R.font.manrope_medium,
            FontWeight.Medium
        ),
        Font(
            R.font.manrope_semibold,
            FontWeight.SemiBold
        ),
        Font(
            R.font.manrope_bold,
            FontWeight.Bold
        ),
        Font(
            R.font.manrope_extrabold,
            FontWeight.ExtraBold
        )
    )

    // Primary and secondary button labels
    val ButtonText = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.6.sp,
        textAlign = TextAlign.Center
    )

    // Welcome screen footer
    val FooterText = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Center
    )

    // Turkish and English language labels
    val LanguageLabel = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Center
    )

    // Supporting descriptions
    val SupportingText = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    )

    // Registration upper heading
    val UpperHeading = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
        lineHeight = 11.sp,
        letterSpacing = 1.6.sp
    )

    // Login screen main heading
    val LoginTitle = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 42.sp,
        letterSpacing = 0.sp
    )

    // Email and password field labels
    val FieldLabel = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    )

    // Text entered inside input fields
    val InputText = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    )

    // Forgot password link
    val LinkText = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    )

    // Alternative authentication divider
    val DividerText = TextStyle(
        fontFamily = HankenGrotesk,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.48.sp,
        textAlign = TextAlign.Center
    )

    // Registration footer link
    val FooterLink = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Center
    )
}
