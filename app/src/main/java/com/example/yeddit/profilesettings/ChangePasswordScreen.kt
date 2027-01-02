package com.example.yeddit.profilesettings

import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent
import com.example.yeddit.AppBackground
import com.example.yeddit.LogoBar

@Composable
fun ChangePasswordScreen(
    onBackClick: () -> Unit = {},
    // Returns an error message, or null when the password was changed
    onConfirm: suspend (currentPassword: String, newPassword: String) -> String? = { _, _ -> null },
    modifier: Modifier = Modifier
) {
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var repeatPassword by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val changedMessage = appText("Your password was changed.", "Şifren değiştirildi.")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        LogoBar(onBackClick = onBackClick)

        Text(
            text = appText("Change password", "Şifre değiştir"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AppAccent,
            modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 24.dp)
        )

        PasswordInput(
            value = currentPassword,
            onValueChange = { currentPassword = it; errorMessage = null },
            placeholder = appText("Current password", "Mevcut şifre")
        )
        Spacer(Modifier.height(12.dp))
        PasswordInput(
            value = newPassword,
            onValueChange = { newPassword = it; errorMessage = null },
            placeholder = appText("New password", "Yeni şifre")
        )
        Spacer(Modifier.height(12.dp))
        PasswordInput(
            value = repeatPassword,
            onValueChange = { repeatPassword = it; errorMessage = null },
            placeholder = appText("Re-enter new password", "Yeni şifreyi tekrar gir")
        )

        if (errorMessage != null) {
            Text(
                text = localizedError(errorMessage ?: ""),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    val error = checkPasswords(currentPassword, newPassword, repeatPassword)
                    if (error != null) {
                        errorMessage = error
                    } else {
                        isSaving = true
                        scope.launch {
                            val result = onConfirm(currentPassword, newPassword)
                            isSaving = false
                            if (result != null) {
                                errorMessage = result
                            } else {
                                Toast.makeText(context, changedMessage, Toast.LENGTH_SHORT).show()
                                onBackClick()
                            }
                        }
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppButton,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .width(160.dp)
                    .height(48.dp)
            ) {
                Text(appText("CONFIRM", "ONAYLA"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Returns an error message, or null when the input is valid
private fun checkPasswords(current: String, newPass: String, repeat: String): String? = when {
    current.isEmpty() -> "Enter your current password"
    newPass.length < 6 -> "New password must be at least 6 characters"
    newPass == current -> "New password must be different from the current one"
    newPass != repeat -> "Passwords do not match"
    else -> null
}

@Composable
private fun PasswordInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AppSurface,
            unfocusedContainerColor = AppSurface,
            focusedBorderColor = AppAccent,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = AppAccent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    )
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ChangePasswordScreenPreview() {
    MaterialTheme { ChangePasswordScreen() }
}