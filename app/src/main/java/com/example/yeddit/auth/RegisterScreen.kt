
package com.example.yeddit.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit,
    onGoogleSignInSuccess: () -> Unit,
    onSignInClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Observes the registration UI state
    val uiState by viewModel.uiState.collectAsState()

    // Controls the visibility of the Google account selector
    var showGoogleAccountSelector by remember {
        mutableStateOf(false)
    }

    // Determines whether the user can interact with the screen
    val isInteractionEnabled =
        !uiState.isLoading &&
                !uiState.isRegistered &&
                !uiState.isGoogleAuthenticated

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

    // Displays the simulated Google account selection dialog
    if (showGoogleAccountSelector) {
        GoogleAccountSelector(
            onAccountSelected = { email ->

                // Closes the account selector
                showGoogleAccountSelector = false

                // Authenticates using the selected account
                viewModel.registerWithGoogle(email)
            },
            onDismiss = {
                showGoogleAccountSelector = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Back button
        TextButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start),
            enabled = isInteractionEnabled
        ) {
            Text("Back")
        }

        Spacer(modifier = Modifier.padding(32.dp))

        // Registration heading
        Text(
            text = "CREATE AN ACCOUNT",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.padding(8.dp))

        Text(
            text = "JOIN THE CAMPUS",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.padding(32.dp))

        // Full name input field
        OutlinedTextField(
            value = uiState.fullName,
            onValueChange = viewModel::updateFullName,
            label = {
                Text("Full Name")
            },
            singleLine = true,
            enabled = isInteractionEnabled,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.padding(16.dp))

        // School email input field
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::updateEmail,
            label = {
                Text("School Email")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            enabled = isInteractionEnabled,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.padding(16.dp))

        // Password input field
        OutlinedTextField(
            value = uiState.password,
            onValueChange = viewModel::updatePassword,
            label = {
                Text("Password")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation = if (uiState.isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = viewModel::togglePasswordVisibility,
                    enabled = isInteractionEnabled
                ) {
                    Text(
                        text = if (uiState.isPasswordVisible) {
                            "Hide"
                        } else {
                            "Show"
                        }
                    )
                }
            },
            singleLine = true,
            enabled = isInteractionEnabled,
            modifier = Modifier.fillMaxWidth()
        )

        // Displays validation or authentication errors
        uiState.errorMessage?.let { errorMessage ->

            Spacer(modifier = Modifier.padding(12.dp))

            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.padding(24.dp))

        // Regular registration button
        Button(
            onClick = viewModel::register,
            enabled = isInteractionEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Create")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Divider between regular registration and Google Sign-In
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "or",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Opens the simulated Google account selector
        OutlinedButton(
            onClick = {
                showGoogleAccountSelector = true
            },
            enabled = isInteractionEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Continue with Google")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Navigates to the login screen
        TextButton(
            onClick = onSignInClick,
            enabled = isInteractionEnabled
        ) {
            Text("Already have an account? Sign In")
        }
    }
}
