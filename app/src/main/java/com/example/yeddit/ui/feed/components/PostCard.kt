package com.example.yeddit.ui.feed.components
import com.example.yeddit.data.model.text
import com.example.yeddit.auth.sampleText
import com.example.yeddit.auth.appText
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.data.model.Post

@Composable
fun PostCard(post: Post, onLikeClick: () -> Unit, onCommentsClick: () -> Unit,
    modifier: Modifier = Modifier, onPostClick: () -> Unit = onCommentsClick,
    expanded: Boolean = false, onTagClick: (String) -> Unit = {}, showTags: Boolean = true,
    onSaveClick: () -> Unit = {}, onAuthorClick: (() -> Unit)? = null, onDelete: (() -> Unit)? = null,
    onReport: (() -> Unit)? = null) {
    val context = LocalContext.current
    val reportThanks = appText("Thanks, your report was received.", "Teşekkürler, şikayetin alındı.")
    var confirmReport by remember { mutableStateOf(false) }
    if (confirmReport && onReport != null) AlertDialog(
        onDismissRequest = { confirmReport = false },
        containerColor = ForumWhite,
        title = { Text(appText("Report post?", "Gönderi şikayet edilsin mi?")) },
        text = { Text(appText("Report this post if you think it breaks the community rules.", "Topluluk kurallarına uymadığını düşünüyorsan bu gönderiyi şikayet edebilirsin.")) },
        confirmButton = {
            TextButton(onClick = {
                confirmReport = false
                onReport()
                Toast.makeText(context, reportThanks, Toast.LENGTH_SHORT).show()
            }) { Text(appText("Report", "Şikayet et")) }
        },
        dismissButton = { TextButton(onClick = { confirmReport = false }) { Text(appText("Cancel", "Vazgeç")) } }
    )
    var confirmDelete by remember { mutableStateOf(false) }
    if (confirmDelete && onDelete != null) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        containerColor = ForumWhite,
        title = { Text(appText("Delete post?", "Gönderi silinsin mi?")) },
        text = { Text(appText("This post and its comments will be removed.", "Bu gönderi ve yorumları kaldırılacak.")) },
        confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text(appText("Delete", "Sil")) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(appText("Cancel", "Vazgeç")) } }
    )
    var menu by remember { mutableStateOf(false) }
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = ForumWhite), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.then(if (!expanded) Modifier.clickable(onClick = onPostClick) else Modifier).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar and name open the author's profile
                val authorClick = if (onAuthorClick != null) Modifier.clickable(onClick = onAuthorClick) else Modifier
                ForumAvatar(post.author.displayName, authorClick, post.author.id)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).then(authorClick)) {
                    Text(sampleText(post.author.displayName), color = ForumInk, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(listOf(sampleText(post.authorSubtitle).ifBlank { post.category.text() }, sampleText(post.createdAt)).joinToString(" · "), color = ForumMuted, style = MaterialTheme.typography.bodySmall)
                }
                if (onDelete != null || onReport != null) {
                    Box {
                        IconButton(onClick = { menu = true }, modifier = Modifier.size(40.dp)) { ForumIcon(R.drawable.yeddit_ic_more, appText("Post options", "Gönderi seçenekleri")) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = ForumWhite) {
                            // Other people's posts can be reported once
                            if (onReport != null) DropdownMenuItem(
                                text = {
                                    Text(
                                        if (post.reportedByMe) appText("Reported", "Şikayet edildi") else appText("Report", "Şikayet et"),
                                        color = if (post.reportedByMe) ForumMuted else ForumWine,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                enabled = !post.reportedByMe,
                                onClick = { menu = false; confirmReport = true }
                            )
                            // Only for the user's own posts
                            if (onDelete != null) DropdownMenuItem(text = { Text(appText("Delete", "Sil"), color = MaterialTheme.colorScheme.error) }, onClick = { menu = false; confirmDelete = true })
                        }
                    }
                }
            }
            if (post.title.isNotBlank()) Text(post.title, fontWeight = FontWeight.Bold, color = ForumInk)
            if (post.content.isNotBlank()) Text(post.content, color = ForumInk, style = if (expanded) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium)
            ForumPhoto(post)
            if (expanded && showTags && post.tags.isNotEmpty()) {
                Text(appText("Tags", "Etiketler"), style = MaterialTheme.typography.labelMedium, color = ForumMuted)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(post.tags.size) { index -> AssistChip(onClick = { onTagClick(post.tags[index]) }, label = { Text("#${post.tags[index]}", color = ForumWine) }) }
                }
            }
            HorizontalDivider(color = ForumLine)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                LikeButton(post.likeCount, post.likedByMe, onLikeClick)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onCommentsClick, contentPadding = PaddingValues(horizontal = 2.dp)) {
                    ForumIcon(R.drawable.yeddit_ic_comment, appText("Comments", "Yorumlar"))
                    Spacer(Modifier.width(5.dp)); Text(post.commentCount.toString(), color = ForumInk)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onSaveClick) {
                    ForumIcon(
                        if (post.savedByMe) R.drawable.campus_ic_bookmark_filled else R.drawable.yeddit_ic_bookmark,
                        if (post.savedByMe) appText("Remove from saved", "Kaydedilenlerden çıkar") else appText("Save", "Kaydet")
                    )
                }
            }
        }
    }
}
