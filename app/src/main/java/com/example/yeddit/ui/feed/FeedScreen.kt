package com.example.yeddit.ui.feed

import com.example.yeddit.auth.appText
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
    onSettings: (() -> Unit)? = null, onNotifications: (() -> Unit)? = null,
    onBookmarks: (() -> Unit)? = null, startPage: String = "feed", startPostId: String? = null,
    onOpenProfile: (String) -> Unit = {}, hasUnread: Boolean = false) {
    val state = viewModel.uiState
    var page by rememberSaveable(startPage) { mutableStateOf(startPage) }
    var detailId by rememberSaveable(startPostId) { mutableStateOf(startPostId) }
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
                onSend = { text, photo -> viewModel.addComment(replyPost.id, text, photo); detailId = replyPost.id; replyId = null })
        } else if (selectedPost != null) {
            FeedPostDetailScreen(post = selectedPost, comments = state.commentsByPostId[selectedPost.id].orEmpty(),
                onBack = { detailId = null }, onLike = { viewModel.toggleLike(selectedPost.id) },
                onSend = { viewModel.addComment(selectedPost.id, it) },
                onReply = { replyFromDetail = true; replyId = selectedPost.id },
                onTag = { tag -> detailId = null; viewModel.selectCategory(Category.ALL); viewModel.search(tag); page = "search" },
                onSave = { viewModel.toggleSave(selectedPost.id) },
                onOpenProfile = onOpenProfile,
                onSaveComment = { viewModel.toggleCommentSave(it) })
        } else if (page == "create") {
            FeedCreatePostScreen(user = viewModel.currentUser, onBack = { goTo("feed") },
                onPublish = { content, tags, category, commentsEnabled, uri ->
                    if (viewModel.createPost(content, tags, category, commentsEnabled, uri)) goTo("feed")
                })
        } else {
            Scaffold(containerColor = ForumBg, topBar = {
                ForumTopBar(
                    isSearch = page == "search",
                    hasUnread = hasUnread,
                    onBack = { goTo("feed") },
                    onSettings = {
                        if (onSettings != null) onSettings()
                        else message = "Ayarlar ekranı ekip entegrasyonunda bağlanacak."
                    },
                    onBookmarks = { onBookmarks?.invoke() },
                    onNotifications = {
                        if (onNotifications != null) onNotifications()
                        else message = "Henüz bildirim yok."
                    }
                )
            }, bottomBar = {
                if (showBottomBar) ForumBottomBar(page, ::goTo, Modifier.navigationBarsPadding())
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                    if (page == "search") {
                        FeedSearchScreen(state = state, onQuery = viewModel::search,
                            onCategory = viewModel::selectCategory, onOpenPost = { detailId = it }, onEvents = { goTo("events") },
                            onOpenProfile = onOpenProfile)
                    } else if (page == "profile" || page == "events") {
                        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(if (page == "profile") com.example.yeddit.auth.appText("Profile", "Profil") else com.example.yeddit.auth.appText("Events", "Etkinlikler"), style = MaterialTheme.typography.headlineSmall)
                            Text(appText("This page is not connected yet.", "Bu ekran diğer ekip üyesinin modülüne bağlanacak."))
                            TextButton(onClick = { goTo("feed") }) { Text(com.example.yeddit.auth.appText("Back to feed", "Akışa dön")) }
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
                            if (posts.isEmpty()) item { Text(com.example.yeddit.auth.appText("No posts found.", "Gönderi bulunamadı."), modifier = Modifier.padding(12.dp)) }
                            items(posts, key = { it.id }) { post ->
                                PostCard(post, { viewModel.toggleLike(post.id) }, { if (post.commentsEnabled) { replyFromDetail = false; replyId = post.id } else detailId = post.id },
                                    onPostClick = { detailId = post.id }, onSaveClick = { viewModel.toggleSave(post.id) },
                                    onAuthorClick = { onOpenProfile(post.author.id) })
                            }
                        }
                    }
                }
            }
        }
        message?.let { text -> AlertDialog(onDismissRequest = { message = null }, text = { Text(text) }, confirmButton = { TextButton(onClick = { message = null }) { Text(appText("OK", "Tamam")) } }) }
    }
}
@Composable
private fun ForumTopBar(
    isSearch: Boolean,
    hasUnread: Boolean,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onBookmarks: () -> Unit,
    onNotifications: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ForumBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .height(64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // No logo on any page (team decision); page title instead
        if (isSearch) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { ForumBackButton(onClick = onBack) }
        } else {
            Text(com.example.yeddit.auth.appText("Home", "Ana sayfa"), color = ForumWine, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TopBarAction(R.drawable.yeddit_ic_settings, com.example.yeddit.auth.appText("Settings", "Ayarlar"), onSettings)

            // Subtle divider between settings and bookmarks.
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .width(1.dp)
                    .height(26.dp)
                    .background(Color(0xFFE6DADA))
            )

            TopBarAction(R.drawable.yeddit_ic_bookmark, com.example.yeddit.auth.appText("Saved", "Kaydedilenler"), onBookmarks)

            // Subtle divider between bookmarks and notifications.
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .width(1.dp)
                    .height(26.dp)
                    .background(Color(0xFFE6DADA))
            )

            Box {
                TopBarAction(R.drawable.yeddit_ic_bell, com.example.yeddit.auth.appText("Notifications", "Bildirimler"), onNotifications)
                // Dot while there are unread notifications
                if (hasUnread) Box(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp).size(9.dp).background(ForumWine, androidx.compose.foundation.shape.CircleShape))
            }
        }
    }
}

@Composable
private fun TopBarAction(iconId: Int, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        ForumIcon(iconId, description, modifier = Modifier.size(25.dp))
    }
}

@Composable
private fun AnnouncementCard(onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9F7)), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { ForumIcon(R.drawable.yeddit_ic_megaphone, null); Spacer(Modifier.width(8.dp)); Text(appText("ANNOUNCEMENT", "DUYURU"), color = ForumWine, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) }
            Text(appText("The Photography Club shared a new event", "Fotoğraf Kulübü Yeni Bir Etkinlik Yükledi"), color = ForumWine, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(appText("Come and join us!", "Sen de aramıza katıl!"), color = ForumMuted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
        }
    }
}
