package com.example.yeddit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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

    fun openFeed(page: String) {
        feedPage = page
        screen = HomeScreen.FEED
    }

    when (screen) {
        HomeScreen.FEED -> FeedScreen(
            viewModel = feedViewModel,
            startPage = feedPage,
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
                modifier = Modifier.fillMaxSize().statusBarsPadding()
            )
        }
    }
}
