package com.example.yeddit.profilesettings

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
        EditScreenTitle("Change Name")

        Text(
            text = "Current name",
            style = MaterialTheme.typography.labelMedium,
            color = EditMutedText,
            modifier = Modifier.padding(start = 20.dp, bottom = 6.dp)
        )
        EditRoundedField(currentName, {}, "Old Name", readOnly = true)
        Spacer(Modifier.height(12.dp))
        EditRoundedField(newName, { newName = it }, "New Name")
        EditErrorText(errorMessage)

        Spacer(Modifier.height(24.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditPrimaryButton(
                text = "CONFIRM",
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