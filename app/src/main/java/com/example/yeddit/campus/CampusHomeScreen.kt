package com.example.yeddit.campus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import com.example.yeddit.campus.feed.FeedScreen
import com.example.yeddit.campus.feed.FeedViewModel
import com.example.yeddit.campus.saved.SavedScreen
import com.example.yeddit.campus.ui.CampusBottomBar
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusNavItem
import com.example.yeddit.campus.ui.CampusTheme
import com.example.yeddit.campus.ui.YedditHeader

// Entry point for Developer 3 (campus events + campus information).
// Matches the Figma "etkinlik" frame: header, card list, floating nav bar.
// Uses simple state instead of navigation-compose so it can be dropped into
// whatever NavHost the team ends up with.
//
// Bottom bar: "Ana sayfa" = Reddit-like feed, "Etkinlikler" (calendar icon) =
// calendar + event list. Search, + and profile belong to other screens.
@Composable
fun CampusHomeScreen(
    modifier: Modifier = Modifier,
    eventsViewModel: EventsViewModel = viewModel(),
    feedViewModel: FeedViewModel = viewModel()
) {
    var tab by rememberSaveable { mutableStateOf(CampusNavItem.HOME) }
    var openEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSaved by rememberSaveable { mutableStateOf(false) }

    CampusTheme {
        Box(modifier.fillMaxSize().background(CampusColors.Background)) {
            val eventId = openEventId
            if (eventId != null) {
                BackHandler { openEventId = null }
                EventDetailScreen(
                    eventId = eventId,
                    viewModel = eventsViewModel,
                    onBack = { openEventId = null },
                    modifier = Modifier.statusBarsPadding()
                )
                return@Box
            }

            if (showSaved) {
                BackHandler { showSaved = false }
                SavedScreen(
                    eventsViewModel = eventsViewModel,
                    feedViewModel = feedViewModel,
                    onBack = { showSaved = false },
                    onEventClick = { openEventId = it.id },
                    modifier = Modifier.statusBarsPadding()
                )
                return@Box
            }

            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                YedditHeader(
                    title = if (tab == CampusNavItem.HOME) "Ana sayfa" else "Etkinlikler",
                    onBookmarkClick = { showSaved = true }
                )
                // Leave room so the last card can scroll above the floating bar
                val listBottom = 48.dp + 24.dp + 24.dp
                when (tab) {
                    CampusNavItem.HOME -> FeedScreen(viewModel = feedViewModel, bottomPadding = listBottom)
                    else -> EventsScreen(
                        onEventClick = { openEventId = it.id },
                        viewModel = eventsViewModel,
                        bottomPadding = listBottom
                    )
                }
            }

            if (tab == CampusNavItem.EVENTS) BackHandler { tab = CampusNavItem.HOME }
            CampusBottomBar(
                selected = tab,
                onSelect = { item ->
                    if (item == CampusNavItem.EVENTS || item == CampusNavItem.HOME) tab = item
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            )
        }
    }
}
