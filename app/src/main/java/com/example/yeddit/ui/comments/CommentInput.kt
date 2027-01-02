package com.example.yeddit.ui.comments

import com.example.yeddit.ui.feed.components.forumButtonColors
import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CommentInput(onSend: (String) -> Unit, modifier: Modifier = Modifier) {
    var text by rememberSaveable { mutableStateOf("") }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(appText("Write a comment", "Yorum yaz")) },
            modifier = Modifier.weight(1f),
            maxLines = 3
        )
        Button(
            enabled = text.isNotBlank(),
            colors = forumButtonColors(),
            onClick = {
                onSend(text.trim())
                text = ""
            }
        ) {
            Text(appText("Send", "Gönder"))
        }
    }
}
