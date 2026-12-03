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
import androidx.compose.runtime.collectAsState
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
import com.example.yeddit.campus.info.CampusInfoScreen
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
// The bottom bar belongs to the whole app; here only "Etkinlikler" is real.
// "Ana sayfa" temporarily opens the campus info screen (not in Figma yet)
// until the shared navigation is merged.
@Composable
fun CampusHomeScreen(
    modifier: Modifier = Modifier,
    eventsViewModel: EventsViewModel = viewModel()
) {
    var tab by rememberSaveable { mutableStateOf(CampusNavItem.EVENTS) }
    var openEventId by rememberSaveable { mutableStateOf<String?>(null) }
    val eventsState by eventsViewModel.uiState.collectAsState()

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

            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                YedditHeader(
                    savedOnly = eventsState.onlySaved,
                    onBookmarkClick = {
                        tab = CampusNavItem.EVENTS
                        eventsViewModel.toggleOnlySaved()
                    }
                )
                // Leave room so the last card can scroll above the floating bar
                val listBottom = 48.dp + 24.dp + 24.dp
                when (tab) {
                    CampusNavItem.HOME -> CampusInfoScreen(bottomPadding = listBottom)
                    else -> EventsScreen(
                        onEventClick = { openEventId = it.id },
                        viewModel = eventsViewModel,
                        bottomPadding = listBottom
                    )
                }
            }

            if (tab == CampusNavItem.HOME) BackHandler { tab = CampusNavItem.EVENTS }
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
