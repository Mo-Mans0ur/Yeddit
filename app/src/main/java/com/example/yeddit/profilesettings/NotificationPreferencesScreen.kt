package com.example.yeddit.profilesettings

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Send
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
fun NotificationPreferencesScreen(
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var general by remember { mutableStateOf(false) }
    var postInteractions by remember { mutableStateOf(true) }
    var events by remember { mutableStateOf(true) }
    var community by remember { mutableStateOf(true) }
    var announcements by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        LogoBar(onBackClick = onBackClick)

        Text(
            text = appText("Notification Preferences", "Bildirim Tercihleri"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AppAccent,
            modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 24.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NotificationRow(Icons.Outlined.Notifications, appText("General Notifications", "Genel Bildirimler"), general) { general = it }
            NotificationRow(Icons.Outlined.FavoriteBorder, appText("Post Interactions", "Gönderi Etkileşimleri"), postInteractions) { postInteractions = it }
            NotificationRow(Icons.Outlined.DateRange, appText("Events", "Etkinlikler"), events) { events = it }
            NotificationRow(Icons.Outlined.Face, appText("Community Updates", "Topluluk Güncellemeleri"), community) { community = it }
            NotificationRow(Icons.Outlined.Send, appText("Yeddit Announcements", "Yeddit Duyuruları"), announcements) { announcements = it }
        }
    }
}

@Composable
private fun NotificationRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = AppButton,
                    checkedThumbColor = Color.White,
                    checkedBorderColor = AppButton,
                    uncheckedTrackColor = themed(Color(0xFFBDBDBD), DarkPalette.SurfaceRaised),
                    uncheckedThumbColor = Color.White,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationPreferencesScreenPreview() {
    MaterialTheme {
        NotificationPreferencesScreen()
    }
}