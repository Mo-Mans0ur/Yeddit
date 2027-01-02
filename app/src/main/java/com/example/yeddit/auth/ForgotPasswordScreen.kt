package com.example.yeddit.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.R

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onBackClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: AuthLanguage = AuthLanguage.EN
) {

    // Observes the forgot password UI state
    val uiState by viewModel.uiState.collectAsState()

    val focusManager = LocalFocusManager.current

    val isEnglish = selectedLanguage == AuthLanguage.EN

    val isRequestEnabled =
        !uiState.isLoading &&
                !uiState.isResetRequested

    // Manrope font family
    val manrope = remember {
        FontFamily(
            Font(
                R.font.manrope_medium,
                FontWeight.Medium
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
    }

    // Hanken Grotesk font family
    val hankenGrotesk = remember {
        FontFamily(
            Font(
                R.font.hanken_grotesk_regular,
                FontWeight.Normal
            ),
            Font(
                R.font.hanken_grotesk_medium,
                FontWeight.Medium
            )
        )
    }

    val emailLabel = if (isEnglish) {
        "University email"
    } else {
        "Üniversite e-postası"
    }

    // Prevents navigation during an active request
    BackHandler(enabled = uiState.isLoading) {
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AuthColors.Background)
    ) {

        val originalDensity = LocalDensity.current

        // Original Figma frame width
        val referenceWidth = 412f

        val scale = minOf(
            maxWidth.value / referenceWidth,
            1f
        )

        val designDensity = Density(
            density = originalDensity.density * scale,
            fontScale = originalDensity.fontScale
        )

        CompositionLocalProvider(
            LocalDensity provides designDensity
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState()),

                contentAlignment = Alignment.TopCenter
            ) {

                Box(
                    modifier = Modifier.size(
                        width = 412.dp,
                        height = 917.dp
                    )
                ) {

                    // Original Figma back button
                    AuthBackButton(
                        onClick = {

                            if (!uiState.isLoading) {

                                focusManager.clearFocus()

                                onBackClick()
                            }
                        },

                        contentDescription = if (isEnglish) {
                            "Back"
                        } else {
                            "Geri"
                        },

                        modifier = Modifier.offset(
                            x = 0.dp,
                            y = 0.dp
                        )
                    )

                    // Original Figma envelope illustration
                    Image(
                        painter = painterResource(
                            id = R.drawable.forgot_password_illustration
                        ),

                        contentDescription = if (isEnglish) {
                            "Password reset illustration"
                        } else {
                            "Şifre sıfırlama görseli"
                        },

                        contentScale = ContentScale.Fit,

                        modifier = Modifier
                            .offset(
                                x = 86.dp,
                                y = 126.dp
                            )
                            .size(
                                width = 240.dp,
                                height = 200.dp
                            )
                    )

                    // Heading and supporting description
                    Column(
                        modifier = Modifier
                            .offset(
                                x = 29.dp,
                                y = 353.dp
                            )
                            .width(354.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(1.dp)
                    ) {

                        // Main heading
                        Box(
                            modifier = Modifier.height(40.dp),

                            contentAlignment =
                                Alignment.CenterStart
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "Forgot your password?"
                                } else {
                                    "Şifreni mi unuttun?"
                                },

                                style = TextStyle(
                                    fontFamily = manrope,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    lineHeight = 33.04.sp,
                                    letterSpacing = (-0.6).sp,
                                    color = AuthColors.HeadingText
                                )
                            )
                        }

                        // Password recovery instructions
                        Text(
                            text = if (isEnglish) {

                                "Enter your university email address " +
                                        "and we'll send you a password reset link.\n" +
                                        "If you can't find it in your inbox, " +
                                        "check your spam folder as well."

                            } else {

                                "Üniversite e-posta adresini gir; " +
                                        "sana hemen bir şifre sıfırlama " +
                                        "bağlantısı gönderelim.\n" +
                                        "Gelen kutunda bulamazsan spam " +
                                        "klasörünü de kontrol et."
                            },

                            style = TextStyle(
                                fontFamily = manrope,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                letterSpacing = 0.sp,
                                color = AuthColors.FooterText
                            )
                        )
                    }

                    // University email label
                    Box(
                        modifier = Modifier
                            .offset(
                                x = 37.dp,
                                y = 491.dp
                            )
                            .size(
                                width = 300.dp,
                                height = 21.dp
                            ),

                        contentAlignment =
                            Alignment.CenterStart
                    ) {

                        Text(
                            text = emailLabel,

                            style = TextStyle(
                                fontFamily = hankenGrotesk,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                letterSpacing = 0.sp,
                                color = AuthColors.FieldLabel
                            )
                        )
                    }

                    // University email input
                    BasicTextField(
                        value = uiState.email,

                        onValueChange = viewModel::updateEmail,

                        enabled = !uiState.isLoading,

                        singleLine = true,

                        textStyle = TextStyle(
                            fontFamily = hankenGrotesk,
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.sp,
                            color = AuthColors.FieldLabel
                        ),

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),

                        keyboardActions = KeyboardActions(
                            onDone = {

                                if (isRequestEnabled) {

                                    focusManager.clearFocus()

                                    viewModel.requestPasswordReset()
                                }
                            }
                        ),

                        cursorBrush = SolidColor(
                            AuthColors.PrimaryText
                        ),

                        modifier = Modifier
                            .offset(
                                x = 29.dp,
                                y = 520.dp
                            )
                            .size(
                                width = 354.dp,
                                height = 50.dp
                            )
                            .clip(RoundedCornerShape(9.dp))
                            .background(AuthColors.InputBackground)
                            .semantics {
                                contentDescription = emailLabel
                            },

                        decorationBox = { innerTextField ->

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),

                                contentAlignment =
                                    Alignment.CenterStart
                            ) {

                                innerTextField()
                            }
                        }
                    )

                    // Displays validation and request errors
                    uiState.errorMessage?.let { errorMessage ->

                        Text(
                            text = errorMessage,

                            style = TextStyle(
                                fontFamily = hankenGrotesk,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                lineHeight = 17.sp
                            ),

                            color = AuthColors.ErrorText,

                            modifier = Modifier
                                .offset(
                                    x = 29.dp,
                                    y = 578.dp
                                )
                                .width(354.dp)
                        )
                    }

                    // Password reset request button
                    Box(
                        modifier = Modifier.offset(
                            x = 39.dp,
                            y = 616.dp
                        )
                    ) {

                        AuthPrimaryButton(
                            text = if (uiState.isLoading) {

                                ""

                            } else if (uiState.isResetRequested) {

                                if (isEnglish) {
                                    "Request completed"
                                } else {
                                    "İstek tamamlandı"
                                }

                            } else {

                                if (isEnglish) {
                                    "Send reset link"
                                } else {
                                    "Sıfırlama bağlantısı gönder"
                                }
                            },

                            enabled = isRequestEnabled,

                            onClick = {

                                focusManager.clearFocus()

                                viewModel.requestPasswordReset()
                            }
                        )

                        // Loading indicator
                        if (uiState.isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(24.dp),

                                color = AuthColors.OnPrimary,

                                strokeWidth = 2.dp
                            )
                        }
                    }

                    // Returns to the Login screen
                    Box(
                        modifier = Modifier
                            .offset(
                                x = 145.dp,
                                y = 675.dp
                            )
                            .size(
                                width = 173.dp,
                                height = 48.dp
                            )
                            .clickable(
                                enabled = !uiState.isLoading,

                                onClick = {

                                    focusManager.clearFocus()

                                    onSignInClick()
                                }
                            )
                    ) {

                        // Small left chevron
                        Canvas(
                            modifier = Modifier
                                .offset(
                                    x = 4.dp,
                                    y = 18.dp
                                )
                                .size(14.dp)
                        ) {

                            val stroke = 1.8.dp.toPx()

                            drawLine(
                                color = AuthColors.PrimaryText,

                                start = Offset(
                                    x = size.width * 0.62f,
                                    y = size.height * 0.25f
                                ),

                                end = Offset(
                                    x = size.width * 0.35f,
                                    y = size.height * 0.5f
                                ),

                                strokeWidth = stroke,

                                cap = StrokeCap.Round
                            )

                            drawLine(
                                color = AuthColors.PrimaryText,

                                start = Offset(
                                    x = size.width * 0.35f,
                                    y = size.height * 0.5f
                                ),

                                end = Offset(
                                    x = size.width * 0.62f,
                                    y = size.height * 0.75f
                                ),

                                strokeWidth = stroke,

                                cap = StrokeCap.Round
                            )
                        }

                        // Return to Login text
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = 17.dp,
                                    y = 16.dp
                                )
                                .size(
                                    width = 150.dp,
                                    height = 16.dp
                                ),

                            contentAlignment =
                                Alignment.CenterStart
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "Back to sign in"
                                } else {
                                    "Giriş ekranına dön"
                                },

                                style = TextStyle(
                                    fontFamily = manrope,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.sp,
                                    color = AuthColors.PrimaryText
                                )
                            )
                        }
                    }

                    // Displays the simulated reset confirmation
                    if (uiState.isResetRequested) {

                        Column(
                            modifier = Modifier
                                .offset(
                                    x = 29.dp,
                                    y = 735.dp
                                )
                                .width(354.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AuthColors.InputBackground)
                                .padding(16.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "Password reset requested"
                                } else {
                                    "Şifre sıfırlama isteği alındı"
                                },

                                style = TextStyle(
                                    fontFamily = manrope,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = AuthColors.PrimaryText
                                ),

                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (isEnglish) {

                                    "Your password reset request was " +
                                            "successful. This is a demo, " +
                                            "so no actual email will be sent."

                                } else {

                                    "Şifre sıfırlama isteğiniz başarılı. " +
                                            "Bu bir demo uygulamasıdır, " +
                                            "gerçek bir e-posta gönderilmeyecektir."
                                },

                                style = TextStyle(
                                    fontFamily = manrope,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = AuthColors.FooterText
                                ),

                                textAlign = TextAlign.Center,

                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}