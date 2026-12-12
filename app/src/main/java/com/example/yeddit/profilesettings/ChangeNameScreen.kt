package com.example.yeddit.profilesettings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ChangeNameScreen(
    onBackClick: () -> Unit = {},
    onConfirmClick: (oldName: String, newName: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var oldName by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }

    EditScaffold(onBackClick, modifier) {
        EditScreenTitle("Change Name")

        EditRoundedField(oldName, { oldName = it }, "Old Name")
        Spacer(Modifier.height(12.dp))
        EditRoundedField(newName, { newName = it }, "New Name")

        Spacer(Modifier.height(24.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditPrimaryButton(
                text = "CONFIRM",
                onClick = { onConfirmClick(oldName, newName) },
                modifier = Modifier.width(160.dp)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ChangeNameScreenPreview() {
    MaterialTheme { ChangeNameScreen() }
}