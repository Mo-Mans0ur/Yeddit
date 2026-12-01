
package com.example.yeddit.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GoogleAccountSelector(
    onAccountSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Select Google Account")
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Please select a Google account to sign in.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Demo Student account
                OutlinedButton(
                    onClick = {
                        onAccountSelected(
                            "demo@std.yeditepe.edu.tr"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Demo Student")

                        Text(
                            text = "demo@std.yeditepe.edu.tr",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Personal account
                OutlinedButton(
                    onClick = {
                        onAccountSelected(
                            "student@gmail.com"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Personal Account")

                        Text(
                            text = "student@gmail.com",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },

        confirmButton = {
            OutlinedButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}
