package com.example.yeddit.profilesettings

import androidx.compose.ui.res.painterResource
import com.example.yeddit.ui.theme.AppTheme
import com.example.yeddit.R
import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
fun SettingsScreen(
    onBackClick: () -> Unit = {},
    onMyAccountClick: () -> Unit = {},
    onNotificationPreferencesClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        LogoBar(onBackClick = onBackClick)

        Text(
            text = com.example.yeddit.auth.appText("Settings", "Ayarlar"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AppAccent,
            modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 24.dp)
        )

        SettingsRow(
            icon = Icons.Outlined.Person,
            title = com.example.yeddit.auth.appText("My Account", "Hesabım"),
            onClick = onMyAccountClick
        )
        Spacer(Modifier.height(24.dp))
        SettingsRow(
            icon = Icons.Outlined.Notifications,
            title = com.example.yeddit.auth.appText("Notification Preferences", "Bildirim Tercihleri"),
            onClick = onNotificationPreferencesClick
        )
        Spacer(Modifier.height(24.dp))
        DarkThemeRow()
        val languageContext = androidx.compose.ui.platform.LocalContext.current
        Spacer(Modifier.height(24.dp))
        Text(com.example.yeddit.auth.appText("Language", "Dil"), modifier = Modifier.padding(start = 20.dp), color = AppAccent)
        com.example.yeddit.auth.AuthLanguageSelector(selectedLanguage = com.example.yeddit.auth.currentAppLanguage(), onLanguageSelected = { com.example.yeddit.auth.AuthLanguageStorage(languageContext).saveLanguage(it) }, modifier = Modifier.padding(start = 20.dp, top = 8.dp))

        // pushes everything below to the bottom of the screen
        Spacer(Modifier.weight(1f))

        Button(
            onClick = onLogoutClick,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppButton,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .height(48.dp)
        ) {
            Text(com.example.yeddit.auth.appText("Log Out", "Çıkış Yap"), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun DarkThemeRow() {
    val context = androidx.compose.ui.platform.LocalContext.current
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
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.campus_ic_moon), contentDescription = null, tint = AppAccent, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Text(
                text = com.example.yeddit.auth.appText("Dark theme", "Koyu tema"),
                color = AppAccent,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = AppTheme.isDark,
                onCheckedChange = { AppTheme.setDark(context, it) },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = AppButton,
                    checkedThumbColor = Color.White,
                    checkedBorderColor = AppButton,
                    uncheckedTrackColor = Color(0xFFBDBDBD),
                    uncheckedThumbColor = Color.White,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun SettingsRow(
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppAccent
            )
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

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen()
    }
}