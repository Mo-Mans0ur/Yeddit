package com.example.yeddit.ui.feed

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.auth.appText
import com.example.yeddit.campus.data.CampusEvent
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
    onOpenProfile: (String) -> Unit = {}, hasUnread: Boolean = false,
    events: List<CampusEvent> = emptyList(), onOpenEvent: (String) -> Unit = {},
    // Set when a single post is opened on top of another screen: closing it goes back there
    onClose: (() -> Unit)? = null, onSearchTag: ((String) -> Unit)? = null, highlightCommentId: String? = null) {
    val state = viewModel.uiState
    var page by rememberSaveable(startPage) { mutableStateOf(startPage) }
    var detailId by rememberSaveable(startPostId) { mutableStateOf(startPostId) }
    var replyId by rememberSaveable { mutableStateOf<String?>(null) }
    var replyCommentId by rememberSaveable { mutableStateOf<String?>(null) }
    // The comment button of a card opens the post at its comments
    var showComments by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    fun closeDetail() { if (onClose != null) onClose() else detailId = null }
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
        if (replyId != null) replyId = null
        else if (detailId != null) closeDetail() else goTo("feed")
    }
    ForumTheme {
        val selectedPost = state.posts.firstOrNull { it.id == detailId }
        val replyPost = state.posts.firstOrNull { it.id == replyId }
        if (replyPost != null) {
            FeedReplyScreen(post = replyPost, user = viewModel.currentUser,
                onBack = { replyId = null },
                onLike = { viewModel.toggleLike(replyPost.id) },
                onSave = { viewModel.toggleSave(replyPost.id) },
                replyTo = state.commentsByPostId[replyPost.id].orEmpty().firstOrNull { it.id == replyCommentId },
                onSend = { text, photo ->
                    // A reply to a reply is added to the same main comment
                    val target = state.commentsByPostId[replyPost.id].orEmpty().firstOrNull { it.id == replyCommentId }
                    viewModel.addComment(replyPost.id, text, photo, target?.parentId ?: target?.id)
                    detailId = replyPost.id; replyId = null })
        } else if (selectedPost != null) {
            FeedPostDetailScreen(post = selectedPost, comments = state.commentsByPostId[selectedPost.id].orEmpty(),
                onBack = { closeDetail() }, onLike = { viewModel.toggleLike(selectedPost.id) },
                onSend = { viewModel.addComment(selectedPost.id, it) },
                onReply = { replyCommentId = null; replyId = selectedPost.id },
                onTag = { tag ->
                    viewModel.selectCategory(Category.ALL); viewModel.search(tag)
                    if (onSearchTag != null) onSearchTag(tag) else { detailId = null; page = "search" }
                },
                onSave = { viewModel.toggleSave(selectedPost.id) },
                onOpenProfile = onOpenProfile,
                onReport = if (viewModel.isMine(selectedPost.author)) null else ({ viewModel.reportPost(selectedPost.id) }),
                onDelete = if (viewModel.isMine(selectedPost.author)) ({ closeDetail(); viewModel.deletePost(selectedPost.id) }) else null,
                onLikeComment = { viewModel.toggleCommentLike(it) },
                onReplyComment = { replyCommentId = it; replyId = selectedPost.id },
                canDelete = { viewModel.isMine(it.author) },
                onDeleteComment = { viewModel.deleteComment(it) },
                highlightCommentId = highlightCommentId,
                startAtComments = showComments,
                backLabel = if (onClose != null) appText("Back", "Geri") else null,
                onSaveComment = { viewModel.toggleCommentSave(it) })
        } else if (page == "create") {
            FeedCreatePostScreen(user = viewModel.currentUser, onBack = { goTo("feed") },
                draft = viewModel.draft, onDraftChange = { viewModel.draft = it },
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
                if (showBottomBar) ForumBottomBar(page, ::goTo, Modifier.navigationBarsPadding(), viewModel.currentUser.id)
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                    if (page == "search") {
                        FeedSearchScreen(state = state, onQuery = viewModel::search,
                            onCategory = viewModel::selectCategory, onOpenPost = { detailId = it }, onEvents = { goTo("events") },
                            onOpenProfile = onOpenProfile, events = events, onOpenEvent = onOpenEvent)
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
                                PostCard(post, { viewModel.toggleLike(post.id) }, { showComments = true; detailId = post.id },
                                    onPostClick = { showComments = false; detailId = post.id }, onSaveClick = { viewModel.toggleSave(post.id) },
                                    onAuthorClick = { onOpenProfile(post.author.id) },
                                    onReport = if (viewModel.isMine(post.author)) null else ({ viewModel.reportPost(post.id) }),
                                    onDelete = if (viewModel.isMine(post.author)) ({ viewModel.deletePost(post.id) }) else null)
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
        // No logo and no title here, like in Figma
        if (isSearch) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { ForumBackButton(onClick = onBack) }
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
                    .background(themed(Color(0xFFE6DADA), DarkPalette.Line))
            )

            TopBarAction(R.drawable.yeddit_ic_bookmark, com.example.yeddit.auth.appText("Saved", "Kaydedilenler"), onBookmarks)

            // Subtle divider between bookmarks and notifications.
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .width(1.dp)
                    .height(26.dp)
                    .background(themed(Color(0xFFE6DADA), DarkPalette.Line))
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
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = ForumWhite), elevation = CardDefaults.cardElevation(defaultElevation = 5.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { ForumIcon(R.drawable.yeddit_ic_megaphone, null); Spacer(Modifier.width(8.dp)); Text(appText("ANNOUNCEMENT", "DUYURU"), color = ForumWine, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) }
            Text(appText("The Photography Club shared a new event", "Fotoğraf Kulübü Yeni Bir Etkinlik Yükledi"), color = ForumWine, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(appText("Come and join us!", "Sen de aramıza katıl!"), color = ForumMuted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
        }
    }
}
