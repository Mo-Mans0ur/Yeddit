package com.example.yeddit.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.auth.appLocale
import com.example.yeddit.auth.appText
import com.example.yeddit.auth.sampleText
import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.hhmm
import com.example.yeddit.campus.data.localized
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.EventCover
import com.example.yeddit.campus.ui.YedditHeader
import com.example.yeddit.ui.feed.components.ForumAvatar
import java.time.format.DateTimeFormatter

// "Bildirimler" frame from Figma: Today / Yesterday sections with white cards,
// a dot on the ones that are not opened yet and a small card for events.
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    isRead: (String) -> Boolean,
    onOpen: (AppNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onBookmarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    var onlyUnread by rememberSaveable { mutableStateOf(false) }
    val visible = if (onlyUnread) notifications.filterNot { isRead(it.id) } else notifications
    val todayTitle = appText("Today", "Bugün")
    val yesterdayTitle = appText("Yesterday", "Dün")

    Column(modifier.fillMaxSize().background(CampusColors.Background)) {
        YedditHeader(
            title = "",
            notificationsOnly = true,
            onBack = onBack,
            onSettingsClick = onSettings,
            onBookmarkClick = onBookmarks
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "page-title") { Text(appText("Notifications", "Bildirimler"), style = CampusText.PageTitle) }
            item(key = "filters") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(appText("All", "Tümü"), !onlyUnread) { onlyUnread = false }
                    Spacer(Modifier.width(8.dp))
                    Pill(appText("Unread", "Okunmamış"), onlyUnread) { onlyUnread = true }
                    Spacer(Modifier.weight(1f))
                    if (notifications.any { !isRead(it.id) }) Text(
                        appText("Mark all read", "Tümünü okundu yap"),
                        style = CampusText.Chip,
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onMarkAllRead).padding(8.dp)
                    )
                }
            }
            if (visible.isEmpty()) item(key = "empty") {
                Text(appText("No new notifications.", "Yeni bildirim yok."), style = CampusText.Meta,
                    modifier = Modifier.padding(24.dp))
            }
            section(todayTitle, visible.filter { it.isToday }, isRead, onOpen)
            section(yesterdayTitle, visible.filterNot { it.isToday }, isRead, onOpen)
        }
    }
}

private fun LazyListScope.section(
    title: String,
    list: List<AppNotification>,
    isRead: (String) -> Boolean,
    onOpen: (AppNotification) -> Unit
) {
    if (list.isEmpty()) return
    item(key = "title-$title") { Text(title, style = CampusText.Attendees) }
    items(list, key = { it.id }) { n -> NotificationCard(n, !isRead(n.id)) { onOpen(n) } }
}

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        style = CampusText.Chip.copy(color = if (selected) Color.White else CampusColors.Maroon),
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(if (selected) CampusColors.Button else CampusColors.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
private fun NotificationCard(n: AppNotification, unread: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CampusColors.Surface)
            .clickable(onClick = onClick).padding(14.dp)
    ) {
        if (n.kind == NotificationKind.EVENT_REMINDER) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(CampusColors.NoticeBackground), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.campus_ic_bookmark), null, tint = CampusColors.Maroon, modifier = Modifier.size(20.dp))
            }
        } else ForumAvatar(n.actorName, userId = n.actorId.ifEmpty { null })
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            val action = when (n.kind) {
                NotificationKind.LIKE -> appText(" liked your post.", " gönderini beğendi.")
                NotificationKind.COMMENT -> appText(" commented on your post.", " gönderine yorum yaptı.")
                NotificationKind.REPLY -> appText(" replied to your comment.", " yorumuna yanıt verdi.")
                NotificationKind.FOLLOW -> appText(" started following you.", " seni takip etmeye başladı.")
                NotificationKind.NEW_EVENT -> appText(" shared a new event.", " yeni bir etkinlik paylaştı.")
                NotificationKind.EVENT_REMINDER -> ""
            }
            val bold = when {
                n.kind != NotificationKind.EVENT_REMINDER -> sampleText(n.actorName)
                n.event?.isJoined == true -> appText("An event you joined is coming up!", "Katıldığın etkinlik yaklaşıyor!")
                else -> appText("An event you saved is coming up!", "Kaydettiğin etkinlik yaklaşıyor!")
            }
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
                    append(action)
                },
                style = CampusText.Body.copy(color = CampusColors.TextPrimary)
            )
            if (!n.quote.isNullOrBlank()) Text(
                "\"${n.quote}\"", style = CampusText.Meta, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (n.kind == NotificationKind.EVENT_REMINDER) Text(
                when (n.daysLeft) {
                    0 -> appText("Today", "Bugün")
                    1 -> appText("Tomorrow", "Yarın")
                    else -> appText("In ${n.daysLeft} days", "${n.daysLeft} gün kaldı")
                },
                style = CampusText.Chip, modifier = Modifier.padding(top = 4.dp)
            )
            n.event?.let { EventMiniCard(it.localized()) }
        }
        if (unread) Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(CampusColors.Maroon))
    }
}

@Composable
private fun EventMiniCard(event: CampusEvent) {
    val date = event.date.format(DateTimeFormatter.ofPattern("d MMMM", appLocale()))
    Row(
        Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(CampusColors.NoticeBackground).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))) {
            EventCover(event.coverImage, event.coverColors, Modifier.fillMaxSize())
        }
        Column(Modifier.padding(start = 10.dp)) {
            Text(event.title, style = CampusText.Attendees, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("$date · ${event.startTime.hhmm()}–${event.endTime.hhmm()}", style = CampusText.Chip)
            Text(event.location, style = CampusText.Price, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
