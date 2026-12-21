package com.example.yeddit.ui.comments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.example.yeddit.R
import com.example.yeddit.data.model.Comment

@Composable
fun CommentItem(comment: Comment, modifier: Modifier = Modifier, onSave: (() -> Unit)? = null) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.author.displayName, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                if (onSave != null) {
                    IconButton(onClick = onSave, modifier = Modifier.size(32.dp)) {
                        Icon(
                            painterResource(if (comment.savedByMe) R.drawable.campus_ic_bookmark_filled else R.drawable.yeddit_ic_bookmark),
                            contentDescription = if (comment.savedByMe) "Yorumu kaydedilenlerden çıkar" else "Yorumu kaydet",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Text(comment.content, style = MaterialTheme.typography.bodyMedium)
            Text(
                comment.createdAt,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
