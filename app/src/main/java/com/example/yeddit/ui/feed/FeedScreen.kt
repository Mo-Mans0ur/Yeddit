package com.example.yeddit.ui.feed

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yeddit.R
import com.example.yeddit.data.model.Category
import com.example.yeddit.ui.feed.components.*
import com.example.yeddit.ui.createpost.FeedCreatePostScreen

/** Kendi navigation sistemini kullanan ekip, showBottomBar=false verebilir. */
@Composable
fun FeedScreen(
    viewModel: FeedViewModel = viewModel(), showBottomBar: Boolean = true,
    onEvents: (() -> Unit)? = null, onProfile: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null, onNotifications: (() -> Unit)? = null
) {
    val state = viewModel.uiState
    var page by rememberSaveable { mutableStateOf("feed") }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    fun goTo(route: String) {
        detailId = null
        when (route) {
            "events" -> if (onEvents != null) onEvents() else page = route
            "profile" -> if (onProfile != null) onProfile() else page = route
            "feed" -> {
                viewModel.search(""); viewModel.selectCategory(Category.ALL); page = route
            }

            else -> page = route
        }
    }
    BackHandler(enabled = detailId != null || page != "feed") {
        if (detailId != null) detailId = null else goTo("feed")
    }
    ForumTheme {
        val selectedPost = state.posts.firstOrNull { it.id == detailId }
        if (selectedPost != null) {
            FeedPostDetailScreen(
                post = selectedPost,
                comments = state.commentsByPostId[selectedPost.id].orEmpty(),
                onBack = { detailId = null },
                onLike = { viewModel.toggleLike(selectedPost.id) },
                onSend = { viewModel.addComment(selectedPost.id, it) },
                onTag = { tag ->
                    detailId =
                        null; viewModel.selectCategory(Category.ALL); viewModel.search(tag); page =
                    "search"
                })
        } else if (page == "create") {
            FeedCreatePostScreen(
                user = viewModel.currentUser, onBack = { goTo("feed") },
                onPublish = { content, tags, category, commentsEnabled, uri ->
                    if (viewModel.createPost(
                            content,
                            tags,
                            category,
                            commentsEnabled,
                            uri
                        )
                    ) goTo("feed")
                })
        } else {
            Scaffold(containerColor = ForumBg, topBar = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painterResource(R.drawable.yeddit_demo_logo),
                        "Yeddit",
                        Modifier
                            .width(74.dp)
                            .height(54.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        if (onSettings != null) onSettings() else message =
                            "Ayarlar ekranı ekip entegrasyonunda bağlanacak."
                    }) { ForumIcon(R.drawable.yeddit_ic_settings, "Ayarlar") }
                    // Bookmark functionality will be connected by the responsible teammate.
                    IconButton(onClick = {}) {
                        ForumIcon(
                            R.drawable.yeddit_ic_bookmark,
                            "Kaydedilenler"
                        )
                    }
                    IconButton(onClick = {
                        if (onNotifications != null) onNotifications() else message =
                            "Henüz bildirim yok."
                    }) { ForumIcon(R.drawable.yeddit_ic_bell, "Bildirimler") }
                }
            }, bottomBar = {
                if (showBottomBar) YedditBottomBar(page, ::goTo, Modifier.navigationBarsPadding())
            }) { padding ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                ) {
                    HorizontalDivider(color = ForumWhite)
                    if (page == "search") {
                        OutlinedTextField(
                            state.search,
                            viewModel::search,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            label = { Text("Gönderi veya #etiket ara") },
                            singleLine = true
                        )
                        CategoryFilter(
                            state.selectedCategory,
                            viewModel::selectCategory,
                            Modifier.padding(vertical = 5.dp)
                        )
                    }
                    if (page == "profile" || page == "events") {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                if (page == "profile") "Profil" else "Etkinlikler",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text("Bu ekran diğer ekip üyesinin modülüne bağlanacak.")
                            TextButton(onClick = { goTo("feed") }) { Text("Akışa dön") }
                        }
                    } else {
                        val posts = if (page == "search") state.visiblePosts else state.posts
                        LazyColumn(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(top = 16.dp, bottom = 14.dp)
                        ) {
                            if (page == "feed") item { AnnouncementCard() }
                            if (posts.isEmpty()) item {
                                Text(
                                    "Gönderi bulunamadı.",
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            items(posts, key = { it.id }) { post ->
                                PostCard(
                                    post,
                                    { viewModel.toggleLike(post.id) },
                                    { detailId = post.id },
                                    onPostClick = { detailId = post.id })
                            }
                        }
                    }
                }
            }
        }
        message?.let { text ->
            AlertDialog(
                onDismissRequest = { message = null },
                text = { Text(text) },
                confirmButton = { TextButton(onClick = { message = null }) { Text("Tamam") } })
        }
    }
}

@Composable
private fun AnnouncementCard() {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ForumWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForumIcon(
                    R.drawable.yeddit_ic_megaphone,
                    null
                ); Spacer(Modifier.width(8.dp)); Text(
                "DUYURU",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
            }
            Text(
                "Fotoğraf Kulübü Yeni Bir Etkinlik Yükledi",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                "Sen de aramıza katıl!",
                color = ForumMuted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}
