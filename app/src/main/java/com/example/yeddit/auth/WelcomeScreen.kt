
package com.example.yeddit.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.yeddit.R

@Composable
fun WelcomeScreen(
    onSignInClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    selectedLanguage: AuthLanguage,
    onLanguageSelected: (AuthLanguage) -> Unit,
    modifier: Modifier = Modifier
) {

    // Uses the shared language state from AuthNavigation
    val isEnglish =
        selectedLanguage == AuthLanguage.EN

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AuthColors.Background)
    ) {

        val originalDensity = LocalDensity.current

        // Original Figma frame dimensions
        val referenceWidth = 412f
        val referenceHeight = 917f

        // Uniform scaling based on available screen space
        val scale = minOf(
            maxWidth.value / referenceWidth,
            maxHeight.value / referenceHeight
        )

        // Scale all dimensions and typography consistently
        val designDensity = Density(
            density = originalDensity.density * scale,
            fontScale = originalDensity.fontScale
        )

        CompositionLocalProvider(
            LocalDensity provides designDensity
        ) {

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(
                        width = 412.dp,
                        height = 917.dp
                    )
            ) {

                // Language selector
                AuthLanguageSelector(
                    selectedLanguage = selectedLanguage,

                    onLanguageSelected = onLanguageSelected,

                    modifier = Modifier.offset(
                        x = 254.dp,
                        y = 21.dp
                    )
                )

                // Original Yeddit logo
                Image(
                    painter = painterResource(
                        id = R.drawable.yeddit_logo
                    ),

                    contentDescription = "Yeddit logo",

                    contentScale = ContentScale.Fit,

                    modifier = Modifier
                        .offset(
                            x = 161.dp,
                            y = 597.dp
                        )
                        .size(
                            width = 93.dp,
                            height = 93.dp
                        )
                )

                // Primary sign-in button
                AuthPrimaryButton(
                    text = if (isEnglish) {
                        "Sign in"
                    } else {
                        "Giriş yap"
                    },

                    onClick = onSignInClick,

                    modifier = Modifier.offset(
                        x = 39.dp,
                        y = 707.dp
                    )
                )

                // Secondary create-account button
                AuthSecondaryButton(
                    text = if (isEnglish) {
                        "Create account"
                    } else {
                        "Hesap oluştur"
                    },

                    onClick = onCreateAccountClick,

                    modifier = Modifier.offset(
                        x = 39.dp,
                        y = 780.dp
                    )
                )

                // University email restriction
                Box(
                    modifier = Modifier
                        .offset(
                            x = 39.5.dp,
                            y = 845.dp
                        )
                        .size(
                            width = 334.dp,
                            height = 16.dp
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (isEnglish) {
                            "Only @std.yeditepe.edu.tr addresses."
                        } else {
                            "Yalnızca @std.yeditepe.edu.tr adresleri."
                        },

                        style = AuthTypography.FooterText,

                        color = AuthColors.FooterText,

                        maxLines = 1,

                        softWrap = false
                    )
                }
            }
        }
    }
}
