package com.example.yeddit.profilesettings

import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// Two options and a confirm button, like the "hesap gizliliği" frame in Figma
@Composable
fun PrivacySettingsScreen(
    initialPrivate: Boolean = false,
    onBackClick: () -> Unit = {},
    onConfirmClick: (isPrivate: Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isPrivate by rememberSaveable { mutableStateOf(initialPrivate) }

    EditScaffold(onBackClick, modifier) {
        EditScreenTitle(appText("Account Privacy", "Hesap Gizliliği"))

        PrivacyOption(appText("Public Account", "Açık Hesap"), selected = !isPrivate) { isPrivate = false }
        Spacer(Modifier.height(12.dp))
        PrivacyOption(appText("Private Account", "Gizli Hesap"), selected = isPrivate) { isPrivate = true }

        Spacer(Modifier.height(24.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditPrimaryButton(
                text = appText("CONFIRM", "ONAYLA"),
                onClick = { onConfirmClick(isPrivate) },
                modifier = Modifier.width(160.dp)
            )
        }
    }
}

@Composable
private fun PrivacyOption(title: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AppButton else AppSurface,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacySettingsScreenPreview() {
    MaterialTheme {
        PrivacySettingsScreen()
    }
}