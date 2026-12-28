package com.example.yeddit.profilesettings

import com.example.yeddit.auth.appText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent
import com.example.yeddit.AppBackground
import com.example.yeddit.LogoBar

@Composable
fun PrivacySettingsScreen(
    initialPrivate: Boolean = false,
    onBackClick: () -> Unit = {},
    onPrivacyChanged: (isPrivate: Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isPrivate by remember { mutableStateOf(initialPrivate) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        LogoBar(onBackClick = onBackClick)

        Text(
            text = appText("Privacy Settings", "Gizlilik Ayarları"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AppAccent,
            modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 24.dp)
        )

        PrivacyOption(
            icon = Icons.Outlined.Person,
            title = appText("Public Account", "Herkese Açık Hesap"),
            selected = !isPrivate,
            onClick = {
                isPrivate = false
                onPrivacyChanged(false)
            }
        )
        Spacer(Modifier.height(24.dp))
        PrivacyOption(
            icon = Icons.Outlined.Lock,
            title = appText("Private Account", "Gizli Hesap"),
            selected = isPrivate,
            onClick = {
                isPrivate = true
                onPrivacyChanged(true)
            }
        )
    }
}

@Composable
private fun PrivacyOption(
    icon: ImageVector,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = if (selected) BorderStroke(2.dp, AppAccent) else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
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
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = AppAccent)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacySettingsScreenPreview() {
    MaterialTheme {
        PrivacySettingsScreen()
    }
}