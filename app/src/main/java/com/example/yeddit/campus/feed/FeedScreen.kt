package com.example.yeddit.campus.feed

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yeddit.R
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.CardShape
import com.example.yeddit.campus.ui.ErrorBox
import com.example.yeddit.campus.ui.LoadingBox

// Home feed, Reddit-like: posts with photos, likes and comments.
// Card style follows the Figma "forum" frame.
@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = viewModel(),
    bottomPadding: Dp = 24.dp
) {
    val state by viewModel.uiState.collectAsState()
    when {
        state.isLoading && state.posts.isEmpty() -> LoadingBox(modifier)
        state.errorMessage != null && state.posts.isEmpty() ->
            ErrorBox(state.errorMessage ?: "", viewModel::load, modifier)
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.announcement?.let { announcement ->
                item(key = "announcement") { AnnouncementCard(announcement) }
            }
            items(state.posts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    commentsOpen = post.id in state.openCommentsFor,
                    onLike = { viewModel.toggleLike(post.id) },
                    onSave = { viewModel.toggleSave(post.id) },
                    onToggleComments = { viewModel.toggleComments(post.id) },
                    onSendComment = { text -> viewModel.addComment(post.id, text) },
                    onSaveComment = { commentId -> viewModel.toggleCommentSave(post.id, commentId) }
                )
            }
        }
    }
}

@Composable
private fun AnnouncementCard(announcement: FeedAnnouncement) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.campus_ic_megaphone),
                contentDescription = null,
                tint = CampusColors.Maroon,
                modifier = Modifier.size(18.dp)
            )
            Text("DUYURU", style = CampusText.AnnouncementLabel, modifier = Modifier.padding(start = 8.dp))
        }
        Text(
            announcement.title,
            style = CampusText.AnnouncementTitle,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(announcement.body, style = CampusText.PostMeta, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun PostCard(
    post: FeedPost,
    commentsOpen: Boolean,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onToggleComments: () -> Unit,
    onSendComment: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSaveComment: (String) -> Unit = {}
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .animateContentSize()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
    ) {
        // Author row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(post.author, 46.dp)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(post.author.name, style = CampusText.PostAuthor)
                Text(
                    "${post.author.subtitle} · ${post.timeLabel}",
                    style = CampusText.PostMeta,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Icon(
                painterResource(R.drawable.campus_ic_more),
                contentDescription = "Diğer",
                tint = CampusColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        if (post.text.isNotBlank()) {
            Text(post.text, style = CampusText.PostBody, modifier = Modifier.padding(top = 14.dp))
        }

        if (post.image != null) {
            Image(
                painterResource(post.image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFE6DAD0))
            )
        }

        // Like / comment / save row
        Row(
            Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionButton(
                icon = if (post.isLiked) R.drawable.campus_ic_heart_filled else R.drawable.campus_ic_heart,
                count = post.likeCount,
                description = if (post.isLiked) "Beğeniyi geri al" else "Beğen",
                onClick = onLike
            )
            Spacer(Modifier.weight(1f))
            ActionButton(
                icon = R.drawable.campus_ic_comment,
                count = post.commentCount,
                description = "Yorumlar",
                onClick = onToggleComments
            )
            Spacer(Modifier.weight(1f))
            Icon(
                painterResource(
                    if (post.isSaved) R.drawable.campus_ic_bookmark_filled else R.drawable.campus_ic_bookmark
                ),
                contentDescription = if (post.isSaved) "Kaydedilenlerden çıkar" else "Kaydet",
                tint = CampusColors.Maroon,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onSave)
                    .padding(6.dp)
                    .size(24.dp)
            )
        }

        if (commentsOpen) {
            CommentsSection(post, onSendComment, onSaveComment)
        }
    }
}

@Composable
private fun ActionButton(
    @DrawableRes icon: Int,
    count: Int,
    description: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            tint = CampusColors.Maroon,
            modifier = Modifier.size(24.dp)
        )
        Text("$count", style = CampusText.PostCount, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun CommentsSection(post: FeedPost, onSend: (String) -> Unit, onSaveComment: (String) -> Unit) {
    var draft by rememberSaveable(post.id) { mutableStateOf("") }
    Column(Modifier.padding(bottom = 8.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEFE7E6)))
        if (post.comments.isEmpty()) {
            Text(
                "İlk yorumu sen yaz.",
                style = CampusText.PostMeta,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
        post.comments.forEach { comment ->
            Row(Modifier.padding(top = 12.dp)) {
                Avatar(comment.author, 30.dp)
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .padding(start = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF6F0EF))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(comment.author.name, style = CampusText.CommentAuthor)
                        Text(
                            "· ${comment.timeLabel}",
                            style = CampusText.PostMeta,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                    Text(comment.text, style = CampusText.CommentBody, modifier = Modifier.padding(top = 2.dp))
                }
                Icon(
                    painterResource(
                        if (comment.isSaved) R.drawable.campus_ic_bookmark_filled else R.drawable.campus_ic_bookmark
                    ),
                    contentDescription = if (comment.isSaved) "Yorumu kaydedilenlerden çıkar" else "Yorumu kaydet",
                    tint = CampusColors.Maroon,
                    modifier = Modifier
                        .padding(start = 4.dp, top = 4.dp)
                        .clip(CircleShape)
                        .clickable { onSaveComment(comment.id) }
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
        }
        if (post.commentCount > post.comments.size) {
            Text(
                "${post.commentCount - post.comments.size} yorum daha",
                style = CampusText.CommentAuthor.copy(color = CampusColors.Maroon),
                modifier = Modifier.padding(start = 40.dp, top = 10.dp)
            )
        }

        // New comment input
        Row(
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF6F0EF))
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f).heightIn(min = 44.dp), contentAlignment = Alignment.CenterStart) {
                if (draft.isEmpty()) Text("Yorum yaz…", style = CampusText.PostMeta)
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    textStyle = CampusText.CommentBody,
                    cursorBrush = SolidColor(CampusColors.Maroon),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        onSend(draft); draft = ""
                    }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (draft.isBlank()) Color(0xFFD9C9CB) else CampusColors.Maroon)
                    .clickable(enabled = draft.isNotBlank()) { onSend(draft); draft = "" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.campus_ic_send),
                    contentDescription = "Gönder",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun Avatar(author: FeedAuthor, size: Dp) {
    if (author.avatar != null) {
        Image(
            painterResource(author.avatar),
            contentDescription = author.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape)
        )
    } else {
        Box(
            Modifier.size(size).clip(CircleShape).background(CampusColors.Maroon),
            contentAlignment = Alignment.Center
        ) {
            if (author.clubIcon != null) {
                Icon(
                    painterResource(author.clubIcon),
                    contentDescription = author.name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
            } else {
                Text(
                    author.name.take(1),
                    style = CampusText.PostAuthor.copy(color = Color.White)
                )
            }
        }
    }
}
