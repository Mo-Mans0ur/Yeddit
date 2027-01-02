package com.example.yeddit.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.R

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit,
    onGoogleSignInSuccess: () -> Unit,
    onSignInClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: AuthLanguage = AuthLanguage.EN
) {

    val uiState by viewModel.uiState.collectAsState()

    val focusManager = LocalFocusManager.current

    val isEnglish = selectedLanguage == AuthLanguage.EN

    var showGoogleAccountSelector by remember {
        mutableStateOf(false)
    }

    val isEnabled =
        !uiState.isLoading &&
                !uiState.isRegistered &&
                !uiState.isGoogleAuthenticated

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

    val hankenGrotesk = remember {
        FontFamily(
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
            )
        )
    }

    // Prevents navigation during authentication
    BackHandler(enabled = !isEnabled) {
    }

    // Navigates after successful regular registration
    LaunchedEffect(uiState.isRegistered) {

        if (uiState.isRegistered) {
            onRegisterSuccess()
        }
    }

    // Navigates after successful Google authentication
    LaunchedEffect(uiState.isGoogleAuthenticated) {

        if (uiState.isGoogleAuthenticated) {
            onGoogleSignInSuccess()
        }
    }

    // Displays the simulated Google account selector
    if (showGoogleAccountSelector) {

        GoogleAccountSelector(
            selectedLanguage = selectedLanguage,

            onAccountSelected = { email ->
                showGoogleAccountSelector = false

                viewModel.registerWithGoogle(email)
            },

            onDismiss = {
                showGoogleAccountSelector = false
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AuthColors.Background)
    ) {

        val originalDensity = LocalDensity.current

        // Original Figma frame width
        val referenceWidth = 412f

        // Maintains the original design proportions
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
                            if (isEnabled) {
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

                    // Registration heading container
                    Column(
                        modifier = Modifier
                            .offset(
                                x = 29.dp,
                                y = 117.dp
                            )
                            .width(354.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        // Small upper heading
                        Box(
                            modifier = Modifier.height(15.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "CREATE ACCOUNT"
                                } else {
                                    "HESAP OLUŞTUR"
                                },

                                style = TextStyle(
                                    fontFamily = manrope,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.6.sp,
                                    color = AuthColors.BrandBordo
                                )
                            )
                        }

                        // Main heading
                        Box(
                            modifier = Modifier.height(35.dp),

                            contentAlignment = Alignment.CenterStart
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "JOIN THE CAMPUS"
                                } else {
                                    "KAMPÜSE KATIL"
                                },

                                style = TextStyle(
                                    fontFamily = manrope,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 30.sp,
                                    lineHeight = 35.4.sp,
                                    letterSpacing = (-0.6).sp,
                                    color = AuthColors.HeadingText
                                )
                            )
                        }

                        // Supporting description
                        Text(
                            text = if (isEnglish) {

                                "Only Yeditepe students can register. " +
                                        "Start with your university email address."

                            } else {

                                "Yalnızca Yeditepe öğrencileri kayıt olabilir. " +
                                        "Üniversite e-posta adresinle başla."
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

                    // Full name label
                    RegistrationFieldLabel(
                        text = if (isEnglish) {
                            "Full name"
                        } else {
                            "Ad soyad"
                        },

                        fontFamily = hankenGrotesk,

                        modifier = Modifier.offset(
                            x = 38.dp,
                            y = 275.dp
                        )
                    )

                    // Full name input
                    RegistrationInput(
                        value = uiState.fullName,

                        onValueChange = viewModel::updateFullName,

                        enabled = isEnabled,

                        fontFamily = hankenGrotesk,

                        modifier = Modifier.offset(
                            x = 30.dp,
                            y = 300.dp
                        )
                    )

                    // University email label
                    RegistrationFieldLabel(
                        text = if (isEnglish) {
                            "University email"
                        } else {
                            "Üniversite e-postası"
                        },

                        fontFamily = hankenGrotesk,

                        modifier = Modifier.offset(
                            x = 38.dp,
                            y = 392.dp
                        )
                    )

                    // University email input
                    RegistrationInput(
                        value = uiState.email,

                        onValueChange = viewModel::updateEmail,

                        enabled = isEnabled,

                        fontFamily = hankenGrotesk,

                        keyboardType = KeyboardType.Email,

                        modifier = Modifier.offset(
                            x = 30.dp,
                            y = 421.dp
                        )
                    )

                    // Password label
                    RegistrationFieldLabel(
                        text = if (isEnglish) {
                            "Password"
                        } else {
                            "Şifre"
                        },

                        fontFamily = hankenGrotesk,

                        modifier = Modifier.offset(
                            x = 38.dp,
                            y = 512.dp
                        )
                    )

                    // Password input
                    RegistrationInput(
                        value = uiState.password,

                        onValueChange = viewModel::updatePassword,

                        enabled = isEnabled,

                        fontFamily = hankenGrotesk,

                        keyboardType = KeyboardType.Password,

                        visualTransformation =
                            if (uiState.isPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },

                        trailingContent = {

                            if (uiState.password.isNotEmpty()) {

                                Text(
                                    text = if (uiState.isPasswordVisible) {

                                        if (isEnglish) "Hide" else "Gizle"

                                    } else {

                                        if (isEnglish) "Show" else "Göster"
                                    },

                                    color = AuthColors.PrimaryText,

                                    fontFamily = hankenGrotesk,

                                    fontWeight = FontWeight.Medium,

                                    fontSize = 12.sp,

                                    modifier = Modifier
                                        .clickable(
                                            enabled = isEnabled,
                                            onClick =
                                                viewModel::togglePasswordVisibility
                                        )
                                        .padding(12.dp)
                                )
                            }
                        },

                        modifier = Modifier.offset(
                            x = 30.dp,
                            y = 542.dp
                        )
                    )

                    // Displays registration validation errors
                    uiState.errorMessage?.let { errorMessage ->

                        Text(
                            text = AuthErrorTranslator.translate(
                                message = errorMessage,
                                language = selectedLanguage
                            ),

                            style = TextStyle(
                                fontFamily = hankenGrotesk,
                                fontSize = 13.sp,
                                lineHeight = 17.sp
                            ),

                            color = MaterialTheme.colorScheme.error,

                            modifier = Modifier
                                .offset(
                                    x = 30.dp,
                                    y = 604.dp
                                )
                                .width(354.dp)
                        )
                    }

                    // Regular registration button
                    Box(
                        modifier = Modifier.offset(
                            x = 39.dp,
                            y = 657.dp
                        )
                    ) {

                        AuthPrimaryButton(
                            text = if (uiState.isLoading) {

                                if (isEnglish) {
                                    "Please wait..."
                                } else {
                                    "Lütfen bekleyin..."
                                }

                            } else {

                                if (isEnglish) {
                                    "Create account"
                                } else {
                                    "Hesap oluştur"
                                }
                            },

                            enabled = isEnabled,

                            onClick = {

                                focusManager.clearFocus()

                                viewModel.register()
                            }
                        )

                        if (uiState.isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 16.dp)
                                    .size(20.dp),

                                color = AuthColors.PrimaryText,

                                strokeWidth = 2.dp
                            )
                        }
                    }

                    // Alternative divider
                    Row(
                        modifier = Modifier
                            .offset(
                                x = 29.dp,
                                y = 721.87.dp
                            )
                            .width(354.dp)
                            .height(23.dp),

                        horizontalArrangement =
                            Arrangement.spacedBy(26.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        HorizontalDivider(
                            modifier = Modifier.weight(1f),

                            thickness = 1.dp,

                            color = AuthColors.DividerLine
                        )

                        Text(
                            text = if (isEnglish) {
                                "or"
                            } else {
                                "veya"
                            },

                            style = TextStyle(
                                fontFamily = hankenGrotesk,
                                fontWeight = FontWeight.ExtraLight,
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                letterSpacing = 0.48.sp,
                                color = AuthColors.FieldLabel
                            )
                        )

                        HorizontalDivider(
                            modifier = Modifier.weight(1f),

                            thickness = 1.dp,

                            color = AuthColors.DividerLine
                        )
                    }

                    // Simulated Google authentication
                    AuthGoogleButton(
                        text = if (isEnglish) {
                            "Continue with Google"
                        } else {
                            "Google ile devam et"
                        },

                        enabled = isEnabled,

                        onClick = {

                            focusManager.clearFocus()

                            showGoogleAccountSelector = true
                        },

                        modifier = Modifier.offset(
                            x = 39.dp,
                            y = 752.dp
                        )
                    )

                    // Existing account footer
                    Row(
                        modifier = Modifier
                            .offset(
                                x = 39.5.dp,
                                y = 820.dp
                            )
                            .width(334.dp),

                        horizontalArrangement = Arrangement.Center,

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = if (isEnglish) {
                                "Already have an account? "
                            } else {
                                "Zaten hesabın var mı? "
                            },

                            fontFamily = manrope,

                            fontWeight = FontWeight.Medium,

                            fontSize = 12.sp,

                            color = AuthColors.FooterText,

                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = if (isEnglish) {
                                "Sign in"
                            } else {
                                "Giriş yap"
                            },

                            fontFamily = manrope,

                            fontWeight = FontWeight.Bold,

                            fontSize = 12.sp,

                            color = AuthColors.BrandBordo,

                            modifier = Modifier.clickable(
                                enabled = isEnabled,

                                onClick = {

                                    focusManager.clearFocus()

                                    onSignInClick()
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

// Registration field label
@Composable
private fun RegistrationFieldLabel(
    text: String,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier.size(
            width = 300.dp,
            height = 21.dp
        ),

        contentAlignment = Alignment.CenterStart
    ) {

        Text(
            text = text,

            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                letterSpacing = 0.sp,
                color = AuthColors.FieldLabel
            )
        )
    }
}

// Registration input field
@Composable
private fun RegistrationInput(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation =
        VisualTransformation.None,
    trailingContent: @Composable (() -> Unit)? = null
) {

    BasicTextField(
        value = value,

        onValueChange = onValueChange,

        enabled = enabled,

        singleLine = true,

        textStyle = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            color = AuthColors.FieldLabel
        ),

        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),

        visualTransformation = visualTransformation,

        cursorBrush = SolidColor(AuthColors.PrimaryText),

        modifier = modifier
            .size(
                width = 354.dp,
                height = 50.dp
            )
            .clip(RoundedCornerShape(9.dp))
            .background(AuthColors.InputBackground),

        decorationBox = { innerTextField ->

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),

                    contentAlignment = Alignment.CenterStart
                ) {

                    innerTextField()
                }

                trailingContent?.invoke()
            }
        }
    )
}