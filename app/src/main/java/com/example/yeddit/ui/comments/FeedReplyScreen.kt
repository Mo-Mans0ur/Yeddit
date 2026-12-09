package com.example.yeddit.ui.comments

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
import com.example.yeddit.data.model.Post
import com.example.yeddit.data.model.User
import com.example.yeddit.ui.feed.components.*

@Composable
fun FeedReplyScreen(post: Post, user: User, onBack: () -> Unit, onLike: () -> Unit, onSend: (String) -> Unit) {
    var content by rememberSaveable(post.id) { mutableStateOf("") }
    Scaffold(containerColor = ForumBg, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            ForumBackButton(onBack)
            Text("Yanıt ver", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f)); ForumLogo(Modifier.size(34.dp))
        }
    }, bottomBar = {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = 16.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForumIcon(R.drawable.yeddit_ic_comment, null, Modifier.size(16.dp), ForumMuted)
                Spacer(Modifier.width(5.dp)); Text("Yanıtın bu gönderinin altında görünecek.", color = ForumMuted, fontSize = 11.sp)
            }
            Button(onClick = { onSend(content.trim()) }, enabled = post.commentsEnabled && content.isNotBlank(), shape = CircleShape, modifier = Modifier.fillMaxWidth().height(49.dp)) {
                Text("Yanıtla", fontWeight = FontWeight.Medium); Spacer(Modifier.width(8.dp)); ForumIcon(R.drawable.yeddit_ic_send, null, tint = Color.White)
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            PostCard(post, onLike, {}, onPostClick = {}, expanded = true, showTags = false)
            Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                VerticalDivider(Modifier.height(32.dp), color = ForumRose)
                Spacer(Modifier.width(10.dp)); Text("${post.author.displayName} adlı kişiye yanıt veriyorsun", color = ForumWine, fontSize = 12.sp)
            }
            Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = ForumWhite), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ForumAvatar(user.displayName); Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) { Text("Sen", fontWeight = FontWeight.Bold); Text("Yanıtın", color = ForumMuted, fontSize = 12.sp) }
                        ForumIcon(R.drawable.yeddit_ic_reply, null)
                    }
                    TextField(content, { if (it.length <= 500) content = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Yanıtını yaz...") }, minLines = 5, maxLines = 9, colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                    HorizontalDivider(color = ForumBg)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // The current Comment model supports text only. The photo icon is a visual placeholder.
                        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { ForumIcon(R.drawable.yeddit_ic_photo, "Görsel ekleme henüz desteklenmiyor") }
                        IconButton(onClick = { if (content.length <= 497) content += " 😊" }) { ForumIcon(R.drawable.yeddit_ic_smile, "Emoji ekle") }
                        Spacer(Modifier.weight(1f)); Text("${content.length} / 500", color = ForumMuted, fontSize = 11.sp)
                    }
                }
            }
            if (!post.commentsEnabled) Text("Bu gönderiye yorum yapma kapalı.", color = ForumMuted)
        }
    }
}
