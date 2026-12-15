
package com.example.yeddit.auth

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onBackClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: AuthLanguage = AuthLanguage.EN
) {

    // Observes the login UI state
    val uiState by viewModel.uiState.collectAsState()

    // Controls the simulated Google account selector
    var showGoogleAccountSelector by remember {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current

    val isEnglish =
        selectedLanguage == AuthLanguage.EN

    // Prevents interaction during authentication
    val isEnabled =
        !uiState.isLoading && !uiState.isLoggedIn

    // Logs changes to Google dialog visibility
    LaunchedEffect(showGoogleAccountSelector) {

        Log.d(
            "YedditGoogle",
            "Dialog visibility: $showGoogleAccountSelector"
        )
    }

    // Navigates after successful authentication
    LaunchedEffect(uiState.isLoggedIn) {

        if (uiState.isLoggedIn) {

            onLoginSuccess()
        }
    }

    // Displays the simulated Google account selector
    if (showGoogleAccountSelector) {

        GoogleAccountSelector(
            selectedLanguage = selectedLanguage,

            onAccountSelected = { email ->
                showGoogleAccountSelector = false

                viewModel.googleSignIn(email)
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

        // Original Figma reference dimensions
        val referenceWidth = 412f
        val referenceHeight = 917f

        // Keeps the original design proportions
        val scale = minOf(
            maxWidth.value / referenceWidth,
            maxHeight.value / referenceHeight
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
                    .align(Alignment.Center)
                    .size(
                        width = 412.dp,
                        height = 917.dp
                    )
                    .imePadding()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        ),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    // Original Figma back button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),

                        contentAlignment =
                            Alignment.CenterStart
                    ) {

                        AuthBackButton(
                            onClick = {

                                if (isEnabled) {

                                    focusManager.clearFocus()

                                    onBackClick()
                                }
                            },

                            contentDescription = if (isEnglish) {
                                "Go back"
                            } else {
                                "Geri dön"
                            }
                        )
                    }

                    // Positions the form at Y = 251
                    Spacer(
                        modifier = Modifier.height(191.dp)
                    )

                    // Sign-in form
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 666.dp)
                            .padding(
                                start = 29.dp,
                                end = 29.dp,
                                top = 56.dp,
                                bottom = 34.dp
                            ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        // Heading and supporting description
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "Sign in"
                                } else {
                                    "Giriş yap"
                                },

                                style = AuthTypography.LoginTitle,

                                color = AuthColors.TitleText
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = if (isEnglish) {
                                    "Welcome back to your school community."
                                } else {
                                    "Okul topluluğuna tekrar hoş geldin."
                                },

                                style = AuthTypography.SupportingText,

                                color = AuthColors.SupportingText
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(48.dp)
                        )

                        // University email field
                        AuthEmailField(
                            value = uiState.email,

                            onValueChange =
                                viewModel::updateEmail,

                            label = if (isEnglish) {
                                "University email"
                            } else {
                                "Üniversite e-postası"
                            },

                            enabled = isEnabled,

                            imeAction = ImeAction.Next
                        )

                        Spacer(
                            modifier = Modifier.height(32.dp)
                        )

                        // Password field
                        AuthPasswordField(
                            value = uiState.password,

                            onValueChange =
                                viewModel::updatePassword,

                            label = if (isEnglish) {
                                "Password"
                            } else {
                                "Şifre"
                            },

                            passwordVisible =
                                uiState.isPasswordVisible,

                            onTogglePasswordVisibility =
                                viewModel::togglePasswordVisibility,

                            enabled = isEnabled,

                            imeAction = ImeAction.Done,

                            keyboardActions = KeyboardActions(
                                onDone = {

                                    if (isEnabled) {

                                        focusManager.clearFocus()

                                        viewModel.login()
                                    }
                                }
                            ),

                            showPasswordText = if (isEnglish) {
                                "Show"
                            } else {
                                "Göster"
                            },

                            hidePasswordText = if (isEnglish) {
                                "Hide"
                            } else {
                                "Gizle"
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(13.dp)
                        )

                        // Forgot password link
                        Box(
                            modifier = Modifier.fillMaxWidth(),

                            contentAlignment =
                                Alignment.CenterEnd
                        ) {

                            Text(
                                text = if (isEnglish) {
                                    "Forgot password?"
                                } else {
                                    "Şifremi unuttum"
                                },

                                style = AuthTypography.LinkText,

                                color = AuthColors.LinkText,

                                modifier = Modifier.clickable(
                                    enabled = isEnabled,

                                    role = Role.Button,

                                    onClick = {

                                        focusManager.clearFocus()

                                        onForgotPasswordClick()
                                    }
                                )
                            )
                        }

                        // Authentication and validation errors
                        uiState.errorMessage?.let { errorMessage ->

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = AuthErrorTranslator.translate(
                                    message = errorMessage,
                                    language = selectedLanguage
                                ),

                                style =
                                    AuthTypography.SupportingText,

                                color = AuthColors.ErrorText,

                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(13.dp)
                        )

                        // Primary sign-in button
                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            AuthPrimaryButton(
                                text = if (uiState.isLoading) {

                                    ""

                                } else if (isEnglish) {

                                    "Sign in"

                                } else {

                                    "Giriş yap"
                                },

                                onClick = {

                                    focusManager.clearFocus()

                                    viewModel.login()
                                },

                                enabled = isEnabled
                            )

                            // Loading indicator
                            if (uiState.isLoading) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(24.dp),

                                    color =
                                        AuthColors.OnPrimary,

                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        // Alternative authentication divider
                        AuthDivider(
                            text = if (isEnglish) {
                                "or"
                            } else {
                                "veya"
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(7.dp)
                        )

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

                                Log.d(
                                    "YedditGoogle",
                                    "Google button clicked"
                                )

                                showGoogleAccountSelector = true
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        // Registration footer
                        AuthFooter(
                            supportingText = if (isEnglish) {
                                "Don't have an account?"
                            } else {
                                "Hesabın yok mu?"
                            },

                            actionText = if (isEnglish) {
                                "Create account"
                            } else {
                                "Hesap oluştur"
                            },

                            enabled = isEnabled,

                            onActionClick = {

                                focusManager.clearFocus()

                                onCreateAccountClick()
                            }
                        )
                    }
                }
            }
        }
    }
}
