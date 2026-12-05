package com.example.yeddit.ui.feed.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.data.model.Post

@Composable
fun PostCard(
    post: Post, onLikeClick: () -> Unit, onCommentsClick: () -> Unit,
    modifier: Modifier = Modifier, onPostClick: () -> Unit = onCommentsClick,
    expanded: Boolean = false, onTagClick: (String) -> Unit = {}
) {
    var menu by remember { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = ForumWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier
                .then(if (!expanded) Modifier.clickable(onClick = onPostClick) else Modifier)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForumAvatar(post.author.displayName)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        post.author.displayName,
                        color = ForumInk,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        listOf(
                            post.authorSubtitle.ifBlank { post.category.displayName },
                            post.createdAt
                        ).joinToString(" · "),
                        color = ForumMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (!expanded) {
                    Box {
                        IconButton(onClick = { menu = true }) {
                            ForumIcon(
                                R.drawable.yeddit_ic_more,
                                "Gönderi seçenekleri"
                            )
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("Gönderiyi aç") },
                                onClick = { menu = false; onPostClick() })
                        }
                    }
                }
            }
            if (post.title.isNotBlank()) Text(
                post.title,
                fontWeight = FontWeight.Bold,
                color = ForumInk
            )
            if (post.content.isNotBlank()) Text(
                post.content,
                color = ForumInk,
                style = if (expanded) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium
            )
            ForumPhoto(post)
            if (expanded && post.tags.isNotEmpty()) {
                Text("Etiketler", style = MaterialTheme.typography.labelMedium, color = ForumMuted)
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        6.dp
                    )
                ) {
                    items(post.tags.size) { index ->
                        AssistChip(
                            onClick = { onTagClick(post.tags[index]) },
                            label = { Text("#${post.tags[index]}", color = ForumWine) })
                    }
                }
            }
            HorizontalDivider(color = ForumBg)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                LikeButton(post.likeCount, post.likedByMe, onLikeClick)
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = onCommentsClick,
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    ForumIcon(R.drawable.yeddit_ic_comment, "Yorumlar")
                    Spacer(Modifier.width(5.dp)); Text(
                    post.commentCount.toString(),
                    color = ForumInk
                )
                }
                Spacer(Modifier.weight(1f))
                // Visual placeholder only. No bookmark state or repository operation.
                IconButton(onClick = {}) {
                    ForumIcon(R.drawable.yeddit_ic_bookmark, "Kaydet")
                }
            }
        }
    }
}
