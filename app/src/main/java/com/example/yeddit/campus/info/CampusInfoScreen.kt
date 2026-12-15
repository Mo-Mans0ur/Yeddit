package com.example.yeddit.campus.info

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yeddit.R
import com.example.yeddit.campus.data.Announcement
import com.example.yeddit.campus.data.CampusInfo
import com.example.yeddit.campus.data.CampusPlace
import com.example.yeddit.campus.data.ImportantContact
import com.example.yeddit.campus.data.ShuttleLine
import com.example.yeddit.campus.data.hhmm
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.CardShape
import com.example.yeddit.campus.ui.CategoryChip
import com.example.yeddit.campus.ui.ErrorBox
import com.example.yeddit.campus.ui.IconLine
import com.example.yeddit.campus.ui.LoadingBox
import com.example.yeddit.campus.ui.SectionTitle
import com.example.yeddit.campus.ui.formatLongDate
import java.time.LocalDateTime

// Not in the Figma file yet; built with the same colors, font and card style
// as the "etkinlik" frame.
@Composable
fun CampusInfoScreen(
    modifier: Modifier = Modifier,
    viewModel: CampusInfoViewModel = viewModel(),
    now: LocalDateTime = LocalDateTime.now(),
    bottomPadding: Dp = 24.dp
) {
    val state by viewModel.uiState.collectAsState()
    val info = state.info
    when {
        state.isLoading && info == null -> LoadingBox(modifier)
        info == null -> ErrorBox(
            state.errorMessage ?: "Kampüs bilgileri yüklenemedi",
            viewModel::load,
            modifier
        )
        else -> CampusInfoContent(info, now, modifier, bottomPadding)
    }
}

@Composable
fun CampusInfoContent(
    info: CampusInfo,
    now: LocalDateTime,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding)
    ) {
        item { SectionTitle("Duyurular", trailing = "${info.announcements.size} yeni") }
        items(info.announcements, key = { it.id }) { announcement ->
            AnnouncementCard(announcement, Modifier.padding(bottom = 12.dp))
        }

        val openCount = info.places.count { it.hours.isOpenAt(now) }
        item { SectionTitle("Kampüs noktaları", trailing = "$openCount açık") }
        item {
            InfoCard {
                info.places.forEachIndexed { index, place ->
                    PlaceRow(place, isOpen = place.hours.isOpenAt(now))
                    if (index != info.places.lastIndex) RowDivider()
                }
            }
        }

        item { SectionTitle("Ring servis") }
        item {
            InfoCard {
                info.shuttles.forEachIndexed { index, line ->
                    ShuttleRow(line, now)
                    if (index != info.shuttles.lastIndex) RowDivider()
                }
            }
        }

        item { SectionTitle("Önemli numaralar") }
        item {
            InfoCard {
                info.contacts.forEachIndexed { index, contact ->
                    ContactRow(contact)
                    if (index != info.contacts.lastIndex) RowDivider()
                }
            }
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) { content() }
}

@Composable
private fun RowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(CampusColors.Divider))
}

// Tap to expand the full announcement text
@Composable
private fun AnnouncementCard(announcement: Announcement, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .clickable { expanded = !expanded }
            .animateContentSize()
            .padding(16.dp)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (announcement.isImportant) CampusColors.Maroon else CampusColors.ChipBackground
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(
                    if (announcement.isImportant) R.drawable.campus_ic_alert
                    else R.drawable.campus_ic_info
                ),
                contentDescription = null,
                tint = if (announcement.isImportant) Color.White else CampusColors.Maroon,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(announcement.title, style = CampusText.CompactTitle.copy(fontSize = CampusText.Club.fontSize * 1.07f))
            Text(
                "${announcement.source} · ${formatLongDate(announcement.date)}",
                style = CampusText.Price
            )
            Text(
                announcement.body,
                style = CampusText.Body,
                maxLines = if (expanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun PlaceRow(place: CampusPlace, isOpen: Boolean) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                place.name,
                style = CampusText.CompactTitle.copy(fontSize = CampusText.Club.fontSize * 1.07f),
                modifier = Modifier.weight(1f)
            )
            OpenBadge(isOpen)
        }
        Row(
            Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryChip(place.category.label)
            IconLine(R.drawable.campus_ic_map_pin, place.location)
        }
        Text(place.hours.label(), style = CampusText.Meta, modifier = Modifier.padding(top = 6.dp))
        if (place.note != null) {
            Text(
                place.note,
                style = CampusText.Meta.copy(color = CampusColors.Maroon),
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun OpenBadge(isOpen: Boolean) {
    val color = if (isOpen) CampusColors.Open else CampusColors.Closed
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            if (isOpen) "Şu an açık" else "Kapalı",
            style = CampusText.Chip.copy(color = color),
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun ShuttleRow(line: ShuttleLine, now: LocalDateTime) {
    val next = line.nextDeparture(now.toLocalTime())
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(line.name, style = CampusText.CompactTitle.copy(fontSize = CampusText.Club.fontSize * 1.07f))
            IconLine(R.drawable.campus_ic_bus, line.route, Modifier.padding(top = 2.dp))
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("Sonraki", style = CampusText.Price)
            Text(
                next?.hhmm() ?: "Bugün yok",
                style = CampusText.CompactTitle.copy(color = CampusColors.Maroon)
            )
        }
    }
}

@Composable
private fun ContactRow(contact: ImportantContact) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.campus_ic_phone),
            contentDescription = null,
            tint = CampusColors.Maroon,
            modifier = Modifier.size(18.dp)
        )
        Text(
            contact.name,
            style = CampusText.Attendees,
            modifier = Modifier.weight(1f).padding(start = 12.dp)
        )
        Text(contact.phone, style = CampusText.Meta)
    }
}
