package com.example.yeddit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yeddit.campus.events.EventDetailScreen
import com.example.yeddit.campus.events.EventsScreen
import com.example.yeddit.campus.events.EventsViewModel
import com.example.yeddit.campus.saved.SavedScreen
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusTheme
import com.example.yeddit.campus.ui.YedditHeader
import com.example.yeddit.profilesettings.ProfileSettingsNavHost
import com.example.yeddit.ui.feed.FeedScreen
import com.example.yeddit.ui.feed.FeedViewModel
import com.example.yeddit.ui.feed.components.ForumBottomBar
import com.example.yeddit.ui.feed.components.ForumTheme
import com.example.yeddit.ui.feed.components.PostCard
import com.example.yeddit.ui.comments.CommentItem

private enum class HomeScreen { FEED, EVENTS, PROFILE, SAVED }

// App shell shown after login. Connects the team's modules:
//  - Ana sayfa, arama, gönderi paylaş, yanıt ver -> community feed (Fatih)
//  - Etkinlikler (calendar) and Kaydedilenler -> campus module (Peker)
//  - Profil and ayarlar -> profilesettings (ishtr)
@Composable
fun YedditHome(onLogout: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(HomeScreen.FEED) }
    // Which page of the feed to open ("feed", "search", "create") when coming
    // back from another module through the bottom bar
    var feedPage by rememberSaveable { mutableStateOf("feed") }
    var openEventId by rememberSaveable { mutableStateOf<String?>(null) }

    val feedViewModel: FeedViewModel = viewModel()
    val eventsViewModel: EventsViewModel = viewModel()

    var feedPostId by rememberSaveable { mutableStateOf<String?>(null) }

    fun openFeed(page: String) {
        feedPage = page
        feedPostId = null
        screen = HomeScreen.FEED
    }

    fun openPost(postId: String) {
        feedPage = "feed"
        feedPostId = postId
        screen = HomeScreen.FEED
    }

    when (screen) {
        HomeScreen.FEED -> FeedScreen(
            viewModel = feedViewModel,
            startPage = feedPage,
            startPostId = feedPostId,
            onEvents = { screen = HomeScreen.EVENTS },
            onProfile = { screen = HomeScreen.PROFILE },
            onSettings = { screen = HomeScreen.PROFILE },
            onBookmarks = { screen = HomeScreen.SAVED }
        )

        HomeScreen.EVENTS -> CampusTheme {
            BackHandler(enabled = openEventId == null) { openFeed("feed") }
            val eventId = openEventId
            if (eventId != null) {
                BackHandler { openEventId = null }
                EventDetailScreen(
                    eventId = eventId,
                    viewModel = eventsViewModel,
                    onBack = { openEventId = null },
                    modifier = Modifier.statusBarsPadding()
                )
            } else {
                Box(Modifier.fillMaxSize().background(CampusColors.Background)) {
                    Column(Modifier.fillMaxSize().statusBarsPadding()) {
                        YedditHeader(
                            title = "Etkinlikler",
                            onSettingsClick = { screen = HomeScreen.PROFILE },
                            onBookmarkClick = { screen = HomeScreen.SAVED }
                        )
                        EventsScreen(
                            onEventClick = { openEventId = it.id },
                            viewModel = eventsViewModel,
                            bottomPadding = 96.dp
                        )
                    }
                    ForumBottomBar(
                        selected = "events",
                        onSelect = { route ->
                            when (route) {
                                "events" -> Unit
                                "profile" -> screen = HomeScreen.PROFILE
                                else -> openFeed(route)
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                    )
                }
            }
        }

        HomeScreen.SAVED -> CampusTheme {
            BackHandler(enabled = openEventId == null) { openFeed("feed") }
            val eventId = openEventId
            if (eventId != null) {
                BackHandler { openEventId = null }
                EventDetailScreen(
                    eventId = eventId,
                    viewModel = eventsViewModel,
                    onBack = { openEventId = null },
                    modifier = Modifier.statusBarsPadding()
                )
            } else {
                SavedScreen(
                    eventsViewModel = eventsViewModel,
                    feedViewModel = feedViewModel,
                    onBack = { openFeed("feed") },
                    onEventClick = { openEventId = it.id },
                    modifier = Modifier.statusBarsPadding()
                )
            }
        }

        HomeScreen.PROFILE -> {
            BackHandler { openFeed("feed") }
            ProfileSettingsNavHost(
                onLogout = onLogout,
                onChangeAccount = onLogout,
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                // Posts / Comments tabs show what the logged-in user shared in the feed
                profileTabContent = { tab ->
                    val me = feedViewModel.currentUser.id
                    val state = feedViewModel.uiState
                    if (tab == 0) {
                        val myPosts = state.posts.filter { it.author.id == me }
                        if (myPosts.isEmpty()) item { ProfileEmpty(com.example.yeddit.auth.appText("No posts yet", "Henüz gönderin yok")) }
                        items(myPosts, key = { it.id }) { post ->
                            ForumTheme {
                                PostCard(
                                    post = post,
                                    onLikeClick = { feedViewModel.toggleLike(post.id) },
                                    onCommentsClick = { openPost(post.id) },
                                    onSaveClick = { feedViewModel.toggleSave(post.id) },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    } else {
                        val myComments = state.commentsByPostId.values.flatten().filter { it.author.id == me }
                        if (myComments.isEmpty()) item { ProfileEmpty(com.example.yeddit.auth.appText("No comments yet", "Henüz yorumun yok")) }
                        items(myComments, key = { it.id }) { comment ->
                            CommentItem(
                                comment = comment,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                    .clickable { openPost(comment.postId) }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(96.dp)) } // room for the bottom bar
                },
                bottomBar = {
                    ForumBottomBar(
                        selected = "profile",
                        onSelect = { route ->
                            when (route) {
                                "profile" -> Unit
                                "events" -> screen = HomeScreen.EVENTS
                                else -> openFeed(route)
                            }
                        },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            )
        }
    }
}

@Composable
private fun ProfileEmpty(text: String) {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Text(text, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
