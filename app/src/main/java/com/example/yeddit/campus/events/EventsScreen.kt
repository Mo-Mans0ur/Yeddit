package com.example.yeddit.campus.events

import com.example.yeddit.campus.data.text
import com.example.yeddit.campus.data.localized
import com.example.yeddit.auth.appLocale
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yeddit.R
import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.EventCategory
import com.example.yeddit.campus.data.hhmm
import com.example.yeddit.campus.ui.AttendeeDots
import com.example.yeddit.campus.ui.BookmarkCircle
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.CampusTheme
import com.example.yeddit.campus.ui.CardShape
import com.example.yeddit.campus.ui.CategoryChip
import com.example.yeddit.campus.ui.DateBadge
import com.example.yeddit.campus.ui.ErrorBox
import com.example.yeddit.campus.ui.EventCover
import com.example.yeddit.campus.ui.IconLine
import com.example.yeddit.campus.ui.LoadingBox
import com.example.yeddit.campus.ui.MaroonPillButton
import com.example.yeddit.campus.ui.formatLongDate
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

@Composable
fun EventsScreen(
    onEventClick: (CampusEvent) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EventsViewModel = viewModel(),
    bottomPadding: androidx.compose.ui.unit.Dp = 24.dp
) {
    val state by viewModel.uiState.collectAsState()
    EventsContent(
        state = state,
        onEventClick = onEventClick,
        onJoinClick = { viewModel.toggleJoin(it.id) },
        onSaveClick = { viewModel.toggleSaved(it.id) },
        onRetry = viewModel::loadEvents,
        onSelectDate = viewModel::selectDate,
        onMonthChange = viewModel::showMonth,
        modifier = modifier,
        bottomPadding = bottomPadding
    )
}

// Stateless version, used by previews and tests.
// Layout follows the Figma "etkinlik" frame: calendar, the events of the day, then
// "Tüm etkinlikler" with the first event as the large card and the rest compact.
@Composable
fun EventsContent(
    state: EventsUiState,
    onEventClick: (CampusEvent) -> Unit,
    onJoinClick: (CampusEvent) -> Unit,
    onSaveClick: (CampusEvent) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectDate: (LocalDate) -> Unit = {},
    onMonthChange: (YearMonth) -> Unit = {},
    bottomPadding: androidx.compose.ui.unit.Dp = 24.dp
) {
    when {
        state.isLoading && state.events.isEmpty() -> LoadingBox(modifier)
        state.errorMessage != null && state.events.isEmpty() ->
            ErrorBox(appText("Events could not be loaded", "Etkinlikler yüklenemedi"), onRetry, modifier)
        else -> {
            // "Tüm etkinlikler" always lists everything; a picked date only changes the day section
            val events = state.allEvents
            val dayEvents = state.dayEvents
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 24.dp, bottom = bottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "page-title") {
                    Column {
                        Text(appText("Event calendar", "Etkinlik takvimi"), style = CampusText.PageTitle)
                        Text(
                            appText("What's happening on campus this week?", "Kampüste bu hafta neler var?"),
                            style = CampusText.Meta,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                item(key = "calendar") {
                    EventCalendar(
                        month = state.visibleMonth,
                        eventDays = state.eventDays,
                        selectedDate = state.day,
                        onSelectDate = onSelectDate,
                        onMonthChange = onMonthChange
                    )
                }
                if (events.isNotEmpty()) {
                    item(key = "day-title") { DayTitle(state.day, state.selectedDate != null, dayEvents) }
                    itemsIndexed(dayEvents, key = { _, event -> "day-${event.id}" }) { index, original ->
                        val event = original.localized()
                        DayEventCard(
                            number = index + 1,
                            event = event,
                            isPending = event.id in state.pendingEventIds,
                            onClick = { onEventClick(event) },
                            onJoinClick = { onJoinClick(event) }
                        )
                    }
                }
                item(key = "list-title") { ListTitle(state.onlySaved) }
                if (events.isEmpty()) {
                    item {
                        Text(
                            if (state.onlySaved) appText("You have no saved events yet.", "Henüz kaydettiğin etkinlik yok.")
                            else appText("No upcoming events.", "Yaklaşan etkinlik yok."),
                            style = CampusText.Meta,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        )
                    }
                }
                itemsIndexed(events, key = { _, event -> event.id }) { index, original ->
                    val event = original.localized()
                    val pending = event.id in state.pendingEventIds
                    if (index == 0) {
                        FeaturedEventCard(
                            event = event,
                            isPending = pending,
                            onClick = { onEventClick(event) },
                            onJoinClick = { onJoinClick(event) },
                            onSaveClick = { onSaveClick(event) }
                        )
                    } else {
                        CompactEventCard(
                            event = event,
                            isPending = pending,
                            onClick = { onEventClick(event) },
                            onSaveClick = { onSaveClick(event) }
                        )
                    }
                }
            }
        }
    }
}

// "1 etkinlik ... Saat aralığı" line and the title of the day section
@Composable
private fun DayTitle(day: LocalDate?, isPicked: Boolean, events: List<CampusEvent>) {
    Column(Modifier.fillMaxWidth()) {
        if (events.isNotEmpty()) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(CampusColors.Maroon))
            Text(
                appText(if (events.size == 1) "1 event" else "${events.size} events", "${events.size} etkinlik"),
                style = CampusText.Price,
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            )
            val hours = "${events.minOf { it.startTime }.hhmm()}–${events.maxOf { it.endTime }.hhmm()}"
            Text(appText("Time: $hours", "Saat aralığı: $hours"), style = CampusText.Price)
        }
        Text(
            when {
                isPicked && day != null -> formatLongDate(day, appLocale())
                day == LocalDate.now() -> appText("Event of the day", "Günün etkinliği")
                else -> appText("Next event", "Sıradaki etkinlik")
            },
            style = CampusText.SectionTitle,
            modifier = Modifier.padding(top = 12.dp)
        )
        if (events.isEmpty()) Text(
            appText("No events on this date.", "Bu tarihte etkinlik yok."),
            style = CampusText.Meta,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun ListTitle(onlySaved: Boolean) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(
            if (onlySaved) appText("Your saved events", "Kaydettiğin etkinlikler") else appText("All events", "Tüm etkinlikler"),
            style = CampusText.SectionTitle
        )
        if (!onlySaved) Text(
            appText("Details and other dates", "Ayrıntılar ve diğer tarihler"),
            style = CampusText.Meta,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// Small card of the day section: number, hours, title, place and club,
// photo on the right with the Katıl button above it
@Composable
private fun DayEventCard(
    number: Int,
    event: CampusEvent,
    isPending: Boolean,
    onClick: () -> Unit,
    onJoinClick: () -> Unit
) {
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(12.dp))
                .background(CampusColors.Surface)
                .clickable(onClick = onClick)
        ) {
            Box(Modifier.padding(vertical = 12.dp).width(3.dp).fillMaxHeight().background(CampusColors.Maroon))
            Column(
                Modifier.weight(1f).padding(start = 12.dp, top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        number.toString().padStart(2, '0'),
                        style = CampusText.Chip,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CampusColors.NumberBadge)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                    Text(
                        "${event.startTime.hhmm()}–${event.endTime.hhmm()}",
                        style = CampusText.Attendees.copy(color = CampusColors.Maroon),
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
                Text(event.title, style = CampusText.CompactTitle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${event.location} · ${event.organizer}", style = CampusText.Price, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    appText("${event.attendeeCount} attending", "${event.attendeeCount} katılımcı") + " · " +
                        if (event.isFree) appText("Free", "Ücretsiz") else "${event.priceTl} ₺",
                    style = CampusText.Price
                )
            }
            EventCover(
                image = event.coverImage,
                colors = event.coverColors,
                modifier = Modifier
                    .padding(start = 10.dp, end = 14.dp, top = 28.dp, bottom = 14.dp)
                    .size(width = 112.dp, height = 82.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
        JoinButton(event, isPending, onJoinClick, Modifier.padding(end = 20.dp).align(Alignment.TopEnd))
    }
}

// Large card: 180dp photo + chip, title, time/place/club rows, description,
// attendees and the Katıl button
@Composable
fun FeaturedEventCard(
    event: CampusEvent,
    isPending: Boolean,
    onClick: () -> Unit,
    onJoinClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .clickable(onClick = onClick)
    ) {
        CardPhoto(event, 180, isPending, onSaveClick)
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)) {
            CategoryChip(event.category.text())
            Text(
                event.title,
                style = CampusText.CardTitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            Column(
                Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconLine(
                    R.drawable.campus_ic_clock,
                    "${event.startTime.hhmm()}–${event.endTime.hhmm()}",
                    iconTint = CampusColors.Maroon
                )
                IconLine(R.drawable.campus_ic_map_pin, event.location)
                IconLine(organizerIcon(event.category), event.organizer)
            }
            Text(
                event.description,
                style = CampusText.Body,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 12.dp)
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AttendeeDots()
                Column(Modifier.weight(1f).padding(start = 9.dp)) {
                    Text(appText("${event.attendeeCount} attending", "${event.attendeeCount} katılımcı"), style = CampusText.Attendees)
                    Text(
                        if (event.isFree) appText("Free", "Ücretsiz") else "${event.priceTl} ₺",
                        style = CampusText.Price
                    )
                }
                JoinButton(event, isPending, onJoinClick)
            }
        }
    }
}

// Compact card: 140dp photo + club, title and place
@Composable
fun CompactEventCard(
    event: CampusEvent,
    isPending: Boolean,
    onClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .clickable(onClick = onClick)
    ) {
        CardPhoto(event, 140, isPending, onSaveClick)
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)) {
            IconLine(
                organizerIcon(event.category),
                event.organizer,
                iconTint = CampusColors.Maroon,
                style = CampusText.Club,
                iconSize = 16.dp,
                gap = 6.dp
            )
            Text(
                event.title,
                style = CampusText.CompactTitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp)
            )
            IconLine(
                R.drawable.campus_ic_map_pin,
                event.location,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun CardPhoto(
    event: CampusEvent,
    heightDp: Int,
    isPending: Boolean,
    onSaveClick: () -> Unit
) {
    EventCover(
        image = event.coverImage,
        colors = event.coverColors,
        modifier = Modifier.fillMaxWidth().height(heightDp.dp)
    ) {
        DateBadge(event.date, Modifier.padding(12.dp).align(Alignment.TopStart))
        BookmarkCircle(
            saved = event.isSaved,
            enabled = !isPending,
            onClick = onSaveClick,
            modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)
        )
    }
}

@Composable
fun JoinButton(
    event: CampusEvent,
    isPending: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when {
        event.isJoined -> appText("Joined", "Katılıyorsun")
        event.isFull -> appText("Full", "Dolu")
        else -> appText("Join", "Katıl")
    }
    MaroonPillButton(
        text = label,
        onClick = onClick,
        enabled = !isPending && (event.isJoined || !event.isFull),
        // Stays maroon after joining, like in Figma
        outlined = false,
        modifier = modifier
    )
}

fun organizerIcon(category: EventCategory): Int = when (category) {
    EventCategory.MUSIC -> R.drawable.campus_ic_music
    EventCategory.STUDENT -> R.drawable.campus_ic_camera
    else -> R.drawable.campus_ic_users
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F3F2, widthDp = 412, heightDp = 917)
@Composable
private fun EventsContentPreview() {
    val walk = CampusEvent(
        id = "p",
        title = "Kampüste fotoğraf yürüyüşü",
        description = "Kampüsün sonbahar ışığını birlikte keşfedelim. " +
            "Telefonunu ya da fotoğraf makineni al, gel.",
        organizer = "Fotoğraf Kulübü",
        category = EventCategory.STUDENT,
        date = LocalDate.of(2026, 11, 6),
        startTime = LocalTime.of(17, 30),
        endTime = LocalTime.of(19, 0),
        location = "Güzel Sanatlar önü",
        attendeeCount = 32,
        coverImage = R.drawable.campus_event_walk
    )
    val concert = walk.copy(
        id = "q",
        title = "Akustik kampüs buluşması",
        organizer = "Müzik Kulübü",
        category = EventCategory.MUSIC,
        date = LocalDate.of(2026, 11, 14),
        location = "Sosyal Tesisler · Etkinlik salonu",
        coverImage = R.drawable.campus_event_concert
    )
    CampusTheme {
        EventsContent(
            state = EventsUiState(isLoading = false, events = listOf(walk, concert)),
            onEventClick = {}, onJoinClick = {}, onSaveClick = {}, onRetry = {},
            modifier = Modifier.background(CampusColors.Background)
        )
    }
}
