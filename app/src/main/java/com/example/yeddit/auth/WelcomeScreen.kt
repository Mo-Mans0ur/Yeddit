package com.example.yeddit.auth

import androidx.compose.ui.graphics.ColorFilter
import com.example.yeddit.ui.theme.AppTheme
import com.example.yeddit.ui.theme.DarkPalette
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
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
    val isEnglish = selectedLanguage == AuthLanguage.EN

    // Bird entrance animation
    val birdProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        birdProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1500,
                easing = FastOutSlowInEasing
            )
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AuthColors.Background)
            .clipToBounds()
    ) {
        val originalDensity = LocalDensity.current

        // Original Figma frame dimensions
        val referenceWidth = 412f
        val referenceHeight = 917f

        // Responsive scaling
        val scale = minOf(
            maxWidth.value / referenceWidth,
            maxHeight.value / referenceHeight
        )

        val designDensity = Density(
            density = originalDensity.density * scale,
            fontScale = originalDensity.fontScale
        )

        // Starting position outside the right edge
        val startOffsetX =
            (maxWidth.value / scale + referenceWidth) / 2f - 106f + 16f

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

                // Animated Yeddit bird
                Image(
                    painter = painterResource(
                        id = R.drawable.yeddit_bird
                    ),
                    contentDescription = "Yeddit bird",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(
                            x = 106.dp,
                            y = 235.dp
                        )
                        .size(
                            width = 200.dp,
                            height = 183.dp
                        )
                        .graphicsLayer {
                            val progress = birdProgress.value
                            val remaining = 1f - progress

                            // Fly in from the right
                            translationX =
                                startOffsetX.dp.toPx() * remaining

                            // Slight downward movement
                            translationY =
                                -140.dp.toPx() * remaining

                            // Subtle landing tilt
                            rotationZ = when {
                                progress < 0.8f ->
                                    -8f * (1f - progress / 0.8f)

                                progress < 0.9f ->
                                    -6f * ((progress - 0.8f) / 0.1f)

                                else ->
                                    -6f * ((1f - progress) / 0.1f)
                            }
                        }
                )

                // Stationary Yeddit wordmark
                Image(
                    painter = painterResource(
                        id = R.drawable.yeddit_wordmark
                    ),
                    contentDescription = "Yeddit",
                    colorFilter = if (AppTheme.isDark) ColorFilter.tint(DarkPalette.Accent) else null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(
                            x = 131.dp,
                            y = 646.dp
                        )
                        .size(
                            width = 150.dp,
                            height = 29.dp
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