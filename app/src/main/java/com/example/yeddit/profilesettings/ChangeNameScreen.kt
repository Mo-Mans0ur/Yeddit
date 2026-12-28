package com.example.yeddit.profilesettings

import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ChangeNameScreen(
    currentName: String = "",
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onConfirmClick: (newName: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var newName by remember { mutableStateOf("") }

    EditScaffold(onBackClick, modifier) {
        EditScreenTitle(appText("Change Name", "İsim Değiştir"))

        Text(
            text = appText("Current name", "Mevcut isim"),
            style = MaterialTheme.typography.labelMedium,
            color = EditMutedText,
            modifier = Modifier.padding(start = 20.dp, bottom = 6.dp)
        )
        EditRoundedField(currentName, {}, appText("Old Name", "Eski isim"), readOnly = true)
        Spacer(Modifier.height(12.dp))
        EditRoundedField(newName, { newName = it }, appText("New Name", "Yeni isim"))
        EditErrorText(errorMessage)

        Spacer(Modifier.height(24.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditPrimaryButton(
                text = appText("CONFIRM", "ONAYLA"),
                onClick = { onConfirmClick(newName) },
                modifier = Modifier.width(160.dp)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ChangeNameScreenPreview() {
    MaterialTheme { ChangeNameScreen(currentName = "Demo Student") }
}