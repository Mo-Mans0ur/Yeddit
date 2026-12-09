package com.example.yeddit.ui.feed

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yeddit.R
import com.example.yeddit.data.model.Category
import com.example.yeddit.ui.feed.components.*
import com.example.yeddit.ui.createpost.FeedCreatePostScreen
import com.example.yeddit.ui.search.FeedSearchScreen
import com.example.yeddit.ui.comments.FeedReplyScreen

/** Kendi navigation sistemini kullanan ekip, showBottomBar=false verebilir. */
@Composable
fun FeedScreen(viewModel: FeedViewModel = viewModel(), showBottomBar: Boolean = true,
    onEvents: (() -> Unit)? = null, onProfile: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null, onNotifications: (() -> Unit)? = null) {
    val state = viewModel.uiState
    var page by rememberSaveable { mutableStateOf("feed") }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var replyId by rememberSaveable { mutableStateOf<String?>(null) }
    var replyFromDetail by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    fun goTo(route: String) {
        detailId = null
        replyId = null
        when (route) {
            "events" -> if (onEvents != null) onEvents() else page = route
            "profile" -> if (onProfile != null) onProfile() else page = route
            "feed" -> { viewModel.search(""); viewModel.selectCategory(Category.ALL); page = route }
            else -> page = route
        }
    }
    BackHandler(enabled = replyId != null || detailId != null || page != "feed") {
        if (replyId != null) { if (!replyFromDetail) detailId = null; replyId = null }
        else if (detailId != null) detailId = null else goTo("feed")
    }
    ForumTheme {
        val selectedPost = state.posts.firstOrNull { it.id == detailId }
        val replyPost = state.posts.firstOrNull { it.id == replyId }
        if (replyPost != null) {
            FeedReplyScreen(post = replyPost, user = viewModel.currentUser,
                onBack = { if (!replyFromDetail) detailId = null; replyId = null },
                onLike = { viewModel.toggleLike(replyPost.id) },
                onSend = { text -> viewModel.addComment(replyPost.id, text); detailId = replyPost.id; replyId = null })
        } else if (selectedPost != null) {
            FeedPostDetailScreen(post = selectedPost, comments = state.commentsByPostId[selectedPost.id].orEmpty(),
                onBack = { detailId = null }, onLike = { viewModel.toggleLike(selectedPost.id) },
                onSend = { viewModel.addComment(selectedPost.id, it) },
                onReply = { replyFromDetail = true; replyId = selectedPost.id },
                onTag = { tag -> detailId = null; viewModel.selectCategory(Category.ALL); viewModel.search(tag); page = "search" })
        } else if (page == "create") {
            FeedCreatePostScreen(user = viewModel.currentUser, onBack = { goTo("feed") },
                onPublish = { content, tags, category, commentsEnabled, uri ->
                    if (viewModel.createPost(content, tags, category, commentsEnabled, uri)) goTo("feed")
                })
        } else {
            Scaffold(containerColor = ForumBg, topBar = {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (page == "search") ForumBackButton { goTo("feed") } else ForumLogo()
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { if (onSettings != null) onSettings() else message = "Ayarlar ekranı ekip entegrasyonunda bağlanacak." }) { ForumIcon(R.drawable.yeddit_ic_settings, "Ayarlar") }
                    // Bookmark functionality will be connected by the responsible teammate.
                    IconButton(onClick = {}) { ForumIcon(R.drawable.yeddit_ic_bookmark, "Kaydedilenler") }
                    IconButton(onClick = { if (onNotifications != null) onNotifications() else message = "Henüz bildirim yok." }) { ForumIcon(R.drawable.yeddit_ic_bell, "Bildirimler") }
                }
            }, bottomBar = {
                if (showBottomBar) ForumBottomBar(page, ::goTo, Modifier.navigationBarsPadding())
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                    if (page == "search") {
                        FeedSearchScreen(state = state, onQuery = viewModel::search,
                            onCategory = viewModel::selectCategory, onOpenPost = { detailId = it }, onEvents = { goTo("events") })
                    } else if (page == "profile" || page == "events") {
                        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(if (page == "profile") "Profil" else "Etkinlikler", style = MaterialTheme.typography.headlineSmall)
                            Text("Bu ekran diğer ekip üyesinin modülüne bağlanacak.")
                            TextButton(onClick = { goTo("feed") }) { Text("Akışa dön") }
                        }
                    } else {
                        val posts = state.posts
                        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 14.dp)) {
                            if (page == "feed") {
                                item {
                                    AnnouncementCard(
                                        onClick = { goTo("events") }
                                    )
                                }
                            }
                            if (posts.isEmpty()) item { Text("Gönderi bulunamadı.", modifier = Modifier.padding(12.dp)) }
                            items(posts, key = { it.id }) { post ->
                                PostCard(post, { viewModel.toggleLike(post.id) }, { if (post.commentsEnabled) { replyFromDetail = false; replyId = post.id } else detailId = post.id },
                                    onPostClick = { detailId = post.id })
                            }
                        }
                    }
                }
            }
        }
        message?.let { text -> AlertDialog(onDismissRequest = { message = null }, text = { Text(text) }, confirmButton = { TextButton(onClick = { message = null }) { Text("Tamam") } }) }
    }
}
@Composable
private fun AnnouncementCard(onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9F7)), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { ForumIcon(R.drawable.yeddit_ic_megaphone, null); Spacer(Modifier.width(8.dp)); Text("DUYURU", color = ForumWine, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) }
            Text("Fotoğraf Kulübü Yeni Bir Etkinlik Yükledi", color = ForumWine, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text("Sen de aramıza katıl!", color = ForumMuted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
        }
    }
}
