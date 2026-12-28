package com.example.yeddit.ui.comments
import com.example.yeddit.ui.feed.components.ForumAvatar
import com.example.yeddit.ui.photos.UriImage
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import com.example.yeddit.auth.sampleText
import com.example.yeddit.auth.appText
import androidx.compose.foundation.clickable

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
fun CommentItem(comment: Comment, modifier: Modifier = Modifier, onSave: (() -> Unit)? = null, onAuthorClick: (() -> Unit)? = null) {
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
                ForumAvatar(comment.author.displayName,
                    Modifier.size(28.dp).then(if (onAuthorClick != null) Modifier.clickable(onClick = onAuthorClick) else Modifier),
                    comment.author.id)
                Spacer(Modifier.width(8.dp))
                Text(sampleText(comment.author.displayName), style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f).then(if (onAuthorClick != null) Modifier.clickable(onClick = onAuthorClick) else Modifier))
                if (onSave != null) {
                    IconButton(onClick = onSave, modifier = Modifier.size(32.dp)) {
                        Icon(
                            painterResource(if (comment.savedByMe) R.drawable.campus_ic_bookmark_filled else R.drawable.yeddit_ic_bookmark),
                            contentDescription = if (comment.savedByMe) appText("Remove comment from saved", "Yorumu kaydedilenlerden çıkar") else appText("Save comment", "Yorumu kaydet"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (comment.content.isNotBlank()) Text(comment.content, style = MaterialTheme.typography.bodyMedium)
            comment.imageUri?.let {
                UriImage(it, appText("Comment photo", "Yorum fotoğrafı"),
                    Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)))
            }
            Text(
                sampleText(comment.createdAt),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
