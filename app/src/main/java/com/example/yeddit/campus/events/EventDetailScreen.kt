package com.example.yeddit.campus.events

import com.example.yeddit.campus.data.text
import com.example.yeddit.campus.data.localized
import com.example.yeddit.auth.appLocale
import com.example.yeddit.auth.appText
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.hhmm
import com.example.yeddit.campus.ui.AttendeeDots
import com.example.yeddit.campus.ui.BookmarkCircle
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.CardShape
import com.example.yeddit.campus.ui.CategoryChip
import com.example.yeddit.campus.ui.DateBadge
import com.example.yeddit.campus.ui.EventCover
import com.example.yeddit.campus.ui.formatLongDate

// Not in the Figma file yet; built with the same colors, font and card style.
// Reads the event from the shared EventsViewModel so join/save stay in sync
// with the list screen.
@Composable
fun EventDetailScreen(
    eventId: String,
    viewModel: EventsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val event = state.events.firstOrNull { it.id == eventId }
    if (event == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(appText("Event not found", "Etkinlik bulunamadı"), style = CampusText.Meta)
        }
        return
    }
    EventDetailContent(
        event = event.localized(),
        isPending = eventId in state.pendingEventIds,
        onBack = onBack,
        onJoinClick = { viewModel.toggleJoin(eventId) },
        onSaveClick = { viewModel.toggleSaved(eventId) },
        modifier = modifier
    )
}

@Composable
fun EventDetailContent(
    event: CampusEvent,
    isPending: Boolean,
    onBack: () -> Unit,
    onJoinClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().background(CampusColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            EventCover(
                event.coverImage,
                event.coverColors,
                Modifier.fillMaxWidth().height(260.dp)
            ) {
                Box(
                    Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CampusColors.ImageButton)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.campus_ic_arrow_left),
                        contentDescription = appText("Back", "Geri"),
                        tint = CampusColors.Maroon,
                        modifier = Modifier.size(20.dp)
                    )
                }
                BookmarkCircle(
                    saved = event.isSaved,
                    enabled = !isPending,
                    onClick = onSaveClick,
                    modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)
                )
                DateBadge(event.date, Modifier.padding(16.dp).align(Alignment.BottomStart))
            }

            Column(Modifier.padding(16.dp)) {
                CategoryChip(event.category.text())
                Text(
                    event.title,
                    style = CampusText.CardTitle.copy(
                        fontSize = CampusText.CardTitle.fontSize * 1.2f,
                        lineHeight = CampusText.CardTitle.lineHeight * 1.15f
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )

                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .clip(CardShape)
                        .background(CampusColors.Surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DetailRow(
                        R.drawable.campus_ic_clock,
                        formatLongDate(event.date, appLocale()),
                        "${event.startTime.hhmm()}–${event.endTime.hhmm()}"
                    )
                    DetailRow(R.drawable.campus_ic_map_pin, event.location, appText("On campus", "Kampüs içi"))
                    DetailRow(organizerIcon(event.category), event.organizer, appText("Organizer", "Düzenleyen"))
                    DetailRow(
                        R.drawable.campus_ic_users,
                        if (event.isFree) appText("Free", "Ücretsiz") else "${event.priceTl} ₺",
                        event.capacity?.let { appText("${event.attendeeCount}/$it people", "${event.attendeeCount}/$it kişi") }
                            ?: appText("${event.attendeeCount} attending", "${event.attendeeCount} katılımcı")
                    )
                }

                Text(
                    appText("About the event", "Etkinlik hakkında"),
                    style = CampusText.SectionTitle,
                    modifier = Modifier.padding(top = 20.dp, bottom = 6.dp)
                )
                Text(event.description, style = CampusText.Body)
            }
        }

        // Sticky bottom bar with the main action
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(CampusColors.Surface)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AttendeeDots()
            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                Text(appText("${event.attendeeCount} attending", "${event.attendeeCount} katılımcı"), style = CampusText.Attendees)
                Text(
                    if (event.isJoined) appText("You are attending", "Katılımın onaylandı")
                    else if (event.isFree) appText("Free", "Ücretsiz") else "${event.priceTl} ₺",
                    style = CampusText.Price.copy(
                        color = if (event.isJoined) CampusColors.Open else CampusColors.TextMuted
                    )
                )
            }
            JoinButton(event = event, isPending = isPending, onClick = onJoinClick)
        }
    }
}

@Composable
private fun DetailRow(@DrawableRes icon: Int, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(CampusColors.ChipBackground)
                .padding(9.dp)
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = CampusColors.Maroon,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, style = CampusText.Attendees.copy(fontSize = CampusText.Meta.fontSize * 1.1f))
            Text(subtitle, style = CampusText.Meta)
        }
    }
}
