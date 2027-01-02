package com.example.yeddit.ui.feed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.Post
import com.example.yeddit.ui.comments.CommentInput
import com.example.yeddit.ui.comments.CommentItem
import com.example.yeddit.ui.feed.components.*

@Composable
fun FeedPostDetailScreen(post: Post, comments: List<Comment>, onBack: () -> Unit, onLike: () -> Unit,
    onSend: (String) -> Unit, onTag: (String) -> Unit, onReply: (() -> Unit)? = null,
    onSave: () -> Unit = {}, onSaveComment: ((String) -> Unit)? = null,
    onOpenProfile: (String) -> Unit = {}, onDelete: (() -> Unit)? = null, onReport: (() -> Unit)? = null,
    onLikeComment: (String) -> Unit = {}, onReplyComment: ((String) -> Unit)? = null,
    canDelete: (Comment) -> Boolean = { false }, onDeleteComment: (String) -> Unit = {},
    highlightCommentId: String? = null, startAtComments: Boolean = false, backLabel: String? = null) {
    // Replies are listed right under the comment they belong to
    val ordered = comments.filter { it.parentId == null }.flatMap { c -> listOf(c) + comments.filter { it.parentId == c.id } }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(highlightCommentId) {
        val index = ordered.indexOfFirst { it.id == highlightCommentId }
        if (index >= 0) listState.scrollToItem(index + 2)
        else if (startAtComments) listState.scrollToItem(1)
    }
    Scaffold(containerColor = ForumBg, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            ForumBackButton(onBack)
            Text(com.example.yeddit.auth.appText("Post", "Gönderi"), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f)); TextButton(onClick = onBack) { Text(backLabel ?: com.example.yeddit.auth.appText("Back to feed", "Akışa dön")) }
        }
    }, bottomBar = {
        Surface(color = ForumWhite) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(12.dp)) {
                if (post.commentsEnabled) {
                    if (onReply != null) Button(onClick = onReply, colors = forumButtonColors(), modifier = Modifier.fillMaxWidth()) { Text(com.example.yeddit.auth.appText("Reply", "Yanıt ver")) }
                    else key(post.id) { CommentInput(onSend) }
                }
                else Text(com.example.yeddit.auth.appText("Comments are disabled for this post.", "Bu gönderiye yorum yapma kapalı."))
            }
        }
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), state = listState, verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
            item { PostCard(post, onLike, { scope.launch { listState.animateScrollToItem(1) } }, onPostClick = {}, expanded = true, onTagClick = onTag, onSaveClick = onSave,
                onAuthorClick = { onOpenProfile(post.author.id) }, onDelete = onDelete, onReport = onReport) }
            item { Text(com.example.yeddit.auth.appText("Comments (${comments.size})", "Yorumlar (${comments.size})"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(4.dp)) }
            if (comments.isEmpty()) item { Text(com.example.yeddit.auth.appText("No comments yet.", "Henüz yorum yok."), color = ForumMuted) }
            items(ordered, key = { it.id }) { c ->
                CommentItem(
                    c,
                    modifier = Modifier.padding(start = if (c.parentId != null) 28.dp else 0.dp),
                    onSave = onSaveComment?.let { f -> { f(c.id) } },
                    onAuthorClick = { onOpenProfile(c.author.id) },
                    onLike = { onLikeComment(c.id) },
                    // Replies stay one level deep: answering a reply adds to the same comment
                    onReply = if (post.commentsEnabled && onReplyComment != null) ({ onReplyComment(c.id) }) else null,
                    onDelete = if (canDelete(c)) ({ onDeleteComment(c.id) }) else null,
                    replyCount = comments.count { it.parentId == c.id },
                    highlighted = c.id == highlightCommentId
                )
            }
        }
    }
}
