package com.example.yeddit.profilesettings

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent
import com.example.yeddit.AppBackground
import com.example.yeddit.LogoBar

internal val EditMutedText get() = themed(Color(0xFF8A7F80), DarkPalette.TextMuted)

@Composable
internal fun EditScaffold(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        LogoBar(onBackClick = onBackClick)
        content()
    }
}

@Composable
internal fun EditScreenTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = AppAccent,
        modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 24.dp)
    )
}

@Composable
internal fun EditRoundedField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = EditMutedText) },
        singleLine = singleLine,
        readOnly = readOnly,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AppSurface,
            unfocusedContainerColor = AppSurface,
            focusedBorderColor = AppAccent,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = AppAccent
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    )
}

@Composable
internal fun EditErrorText(message: String?) {
    if (message != null) {
        Text(
            text = localizedError(message),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
    }
}

@Composable
internal fun EditPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppButton,
            contentColor = Color.White
        ),
        modifier = modifier.height(48.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun EditSectionHeading(title: String, description: String) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = EditMutedText
        )
    }
}

@Composable
internal fun EditProfileRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = AppAccent)
            Spacer(Modifier.width(16.dp))
            Text(
                text = title,
                color = AppAccent,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AppAccent
            )
        }
    }
}

// Validation messages are created in English outside of Compose; this shows them in the app language
@Composable
internal fun localizedError(message: String): String = appText(
    message,
    when {
        message == "Name cannot be empty" -> "İsim boş olamaz"
        message.startsWith("Name must be at least") -> "İsim en az 2 karakter olmalı"
        message.startsWith("Name must be at most") -> "İsim çok uzun"
        message.startsWith("Biography must be at most") -> "Biyografi çok uzun"
        message == "Class info cannot be empty" -> "Sınıf bilgisi boş olamaz"
        message == "Department cannot be empty" -> "Bölüm boş olamaz"
        message == "Enter your current password" -> "Mevcut şifreni gir"
        message.startsWith("New password must be at least") -> "Yeni şifre en az 6 karakter olmalı"
        message.startsWith("New password must be different") -> "Yeni şifre eskisinden farklı olmalı"
        message == "Current password is not correct" -> "Mevcut şifre yanlış"
        message == "Could not connect to the server" -> "Sunucuya bağlanılamadı. Lütfen tekrar dene."
        message == "Passwords do not match" -> "Şifreler eşleşmiyor"
        message.startsWith("Unable to save") -> "Değişiklikler kaydedilemedi. Tekrar dene."
        else -> message
    }
)
