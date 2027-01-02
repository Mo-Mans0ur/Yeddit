package com.example.yeddit.ui.comments

import com.example.yeddit.ui.photos.UriImage
import com.example.yeddit.ui.photos.GallerySheet
import com.example.yeddit.ui.photos.GalleryKind
import androidx.compose.ui.draw.clip
import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.R
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.Post
import com.example.yeddit.data.model.User
import com.example.yeddit.ui.feed.components.*

@Composable
fun FeedReplyScreen(post: Post, user: User, onBack: () -> Unit, onLike: () -> Unit, onSend: (String, String?) -> Unit, replyTo: Comment? = null, onSave: () -> Unit = {}) {
    var content by rememberSaveable(post.id, replyTo?.id) { mutableStateOf("") }
    var imageUri by rememberSaveable(post.id, replyTo?.id) { mutableStateOf<String?>(null) }
    var showGallery by rememberSaveable { mutableStateOf(false) }
    if (showGallery) GallerySheet(GalleryKind.POST, onDismiss = { showGallery = false }) { picked ->
        imageUri = picked
        showGallery = false
    }
    Scaffold(containerColor = ForumBg, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            ForumBackButton(onBack)
            Text(appText("Reply", "Yanıt ver"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
        }
    }, bottomBar = {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = 16.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForumIcon(R.drawable.yeddit_ic_comment, null, Modifier.size(16.dp), ForumMuted)
                Spacer(Modifier.width(5.dp)); Text(if (replyTo != null) appText("Your reply will appear under this comment.", "Yanıtın bu yorumun altında görünecek.")
                    else appText("Your reply will appear under this post.", "Yanıtın bu gönderinin altında görünecek."), color = ForumMuted, fontSize = 11.sp)
            }
            Button(onClick = { onSend(content.trim(), imageUri) }, enabled = post.commentsEnabled && (content.isNotBlank() || imageUri != null), shape = CircleShape, colors = forumButtonColors(), modifier = Modifier.fillMaxWidth().height(49.dp)) {
                Text(appText("Reply", "Yanıtla"), fontWeight = FontWeight.Medium); Spacer(Modifier.width(8.dp)); ForumIcon(R.drawable.yeddit_ic_send, null, tint = Color.White)
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            // Shows what is being answered: the comment, or the post itself
            if (replyTo != null) CommentItem(replyTo)
            else PostCard(post, onLike, {}, onPostClick = {}, expanded = true, showTags = false, onSaveClick = onSave)
            val target = replyTo?.author?.displayName ?: post.author.displayName
            Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                VerticalDivider(Modifier.height(32.dp), color = ForumRose)
                Spacer(Modifier.width(10.dp)); Text(appText("You are replying to $target", "$target adlı kişiye yanıt veriyorsun"), color = ForumWine, fontSize = 12.sp)
            }
            Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = ForumWhite), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ForumAvatar(user.displayName, userId = user.id); Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) { Text(appText("You", "Sen"), fontWeight = FontWeight.Bold); Text(appText("Your reply", "Yanıtın"), color = ForumMuted, fontSize = 12.sp) }
                        ForumIcon(R.drawable.yeddit_ic_reply, null)
                    }
                    TextField(content, { if (it.length <= 500) content = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text(appText("Write your reply...", "Yanıtını yaz...")) }, minLines = 5, maxLines = 9, colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                    imageUri?.let { picked ->
                        UriImage(picked, null, Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)))
                        TextButton(onClick = { imageUri = null }) { Text(appText("Remove photo", "Görseli kaldır")) }
                    }
                    HorizontalDivider(color = ForumBg)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showGallery = true }) { ForumIcon(R.drawable.yeddit_ic_photo, appText("Add photo", "Fotoğraf ekle")) }
                        IconButton(onClick = { if (content.length <= 497) content += " 😊" }) { ForumIcon(R.drawable.yeddit_ic_smile, appText("Add emoji", "Emoji ekle")) }
                        Spacer(Modifier.weight(1f)); Text("${content.length} / 500", color = ForumMuted, fontSize = 11.sp)
                    }
                }
            }
            if (!post.commentsEnabled) Text(appText("Comments are disabled for this post.", "Bu gönderiye yorum yapma kapalı."), color = ForumMuted)
        }
    }
}
