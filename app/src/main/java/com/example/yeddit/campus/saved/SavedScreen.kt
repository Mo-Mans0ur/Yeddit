package com.example.yeddit.campus.saved

import com.example.yeddit.ui.feed.components.ForumAvatar
import com.example.yeddit.campus.data.localized
import com.example.yeddit.auth.sampleText
import com.example.yeddit.auth.appLocale
import com.example.yeddit.auth.appText
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.hhmm
import com.example.yeddit.campus.events.EventsViewModel
import com.example.yeddit.campus.events.JoinButton
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.Post
import com.example.yeddit.ui.feed.FeedViewModel
import com.example.yeddit.ui.feed.components.PostCard
import com.example.yeddit.campus.ui.BookmarkCircle
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.CardShape
import com.example.yeddit.campus.ui.DateBadge
import com.example.yeddit.campus.ui.EventCover
import com.example.yeddit.campus.ui.IconLine
import com.example.yeddit.campus.ui.YedditHeader
import java.time.format.DateTimeFormatter

enum class SavedFilter { ALL, POSTS, COMMENTS, EVENTS }

@Composable
private fun SavedFilter.text() = when (this) {
    SavedFilter.ALL -> appText("All", "Tümü")
    SavedFilter.POSTS -> appText("Posts", "Gönderiler")
    SavedFilter.COMMENTS -> appText("Comments", "Yorumlar")
    SavedFilter.EVENTS -> appText("Events", "Etkinlikler")
}

// "Kaydedilenler" page, separate from the events tab. Shows everything the
// user bookmarked: events, posts and comments. Layout follows the Figma
// "Kaydedilenler" frame, plus filter chips for the three kinds.
@Composable
fun SavedScreen(
    eventsViewModel: EventsViewModel,
    feedViewModel: FeedViewModel,
    onBack: () -> Unit,
    hasUnread: Boolean = false,
    onEventClick: (CampusEvent) -> Unit,
    onOpenPost: (String) -> Unit = {},
    onOpenComment: (Comment) -> Unit = {},
    onOpenProfile: (String) -> Unit = {},
    onSettings: () -> Unit = {},
    onNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val eventsState by eventsViewModel.uiState.collectAsState()
    // Posts and comments come from the community feed module (Compose state)
    val feedState = feedViewModel.uiState
    var filter by rememberSaveable { mutableStateOf(SavedFilter.ALL) }

    val savedEvents = eventsState.events.filter { it.isSaved }
    val savedPosts = feedState.posts.filter { it.savedByMe }
    val savedComments = feedState.posts.flatMap { post ->
        feedState.commentsByPostId[post.id].orEmpty().filter { it.savedByMe }.map { post to it }
    }
    val total = savedEvents.size + savedPosts.size + savedComments.size

    Column(modifier.fillMaxSize().background(CampusColors.Background)) {
        YedditHeader(title = "", savedOnly = true, hasUnread = hasUnread, onBack = onBack, onBookmarkClick = onBack,
            onSettingsClick = onSettings, onNotificationsClick = onNotifications)

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "title") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("Saved", "Kaydedilenler"), style = CampusText.PageTitle, modifier = Modifier.weight(1f))
                    Text(appText("$total saved", "$total kayıt"), style = CampusText.Price)
                }
            }
            item(key = "filters") {
                FilterChips(
                    selected = filter,
                    counts = mapOf(
                        SavedFilter.ALL to total,
                        SavedFilter.POSTS to savedPosts.size,
                        SavedFilter.COMMENTS to savedComments.size,
                        SavedFilter.EVENTS to savedEvents.size
                    ),
                    onSelect = { filter = it }
                )
            }

            val showEvents = filter == SavedFilter.ALL || filter == SavedFilter.EVENTS
            val showPosts = filter == SavedFilter.ALL || filter == SavedFilter.POSTS
            val showComments = filter == SavedFilter.ALL || filter == SavedFilter.COMMENTS
            val nothing = (!showEvents || savedEvents.isEmpty()) &&
                (!showPosts || savedPosts.isEmpty()) &&
                (!showComments || savedComments.isEmpty())

            if (nothing) {
                item(key = "empty") { EmptySaved(filter) }
            }

            if (showEvents && savedEvents.isNotEmpty()) {
                if (filter == SavedFilter.ALL) item(key = "h-events") { SectionLabel(appText("Events", "Etkinlikler")) }
                items(savedEvents, key = { "e-" + it.id }) { original ->
                    val event = original.localized()
                    val pending = event.id in eventsState.pendingEventIds
                    if (event.id == savedEvents.first().id) {
                        SavedEventCard(
                            event = event,
                            isPending = pending,
                            onClick = { onEventClick(event) },
                            onUnsave = { eventsViewModel.toggleSaved(event.id) },
                            onJoin = { eventsViewModel.toggleJoin(event.id) }
                        )
                    } else {
                        SavedEventRow(
                            event = event,
                            onClick = { onEventClick(event) },
                            onUnsave = { eventsViewModel.toggleSaved(event.id) }
                        )
                    }
                }
            }

            if (showPosts && savedPosts.isNotEmpty()) {
                if (filter == SavedFilter.ALL) item(key = "h-posts") { SectionLabel(appText("Posts", "Gönderiler")) }
                items(savedPosts, key = { "p-" + it.id }) { post ->
                    PostCard(
                        post = post,
                        onLikeClick = { feedViewModel.toggleLike(post.id) },
                        onCommentsClick = { onOpenPost(post.id) },
                        onAuthorClick = { onOpenProfile(post.author.id) },
                        onSaveClick = { feedViewModel.toggleSave(post.id) },
                        onDelete = if (feedViewModel.isMine(post.author)) ({ feedViewModel.deletePost(post.id) }) else null,
                        onReport = if (feedViewModel.isMine(post.author)) null else ({ feedViewModel.reportPost(post.id) })
                    )
                }
            }

            if (showComments && savedComments.isNotEmpty()) {
                if (filter == SavedFilter.ALL) item(key = "h-comments") { SectionLabel(appText("Comments", "Yorumlar")) }
                items(savedComments, key = { (_, c) -> "c-" + c.id }) { (post, comment) ->
                    SavedCommentCard(
                        post = post,
                        comment = comment,
                        onUnsave = { feedViewModel.toggleCommentSave(comment.id) },
                        onOpen = { onOpenComment(comment) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChips(
    selected: SavedFilter,
    counts: Map<SavedFilter, Int>,
    onSelect: (SavedFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SavedFilter.entries) { f ->
            val isSelected = f == selected
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) CampusColors.Button else CampusColors.Surface)
                    .clickable { onSelect(f) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    f.text(),
                    style = CampusText.Chip.copy(
                        color = if (isSelected) Color.White else CampusColors.Maroon,
                        fontSize = CampusText.Chip.fontSize * 1.1f
                    )
                )
                Text(
                    "${counts[f] ?: 0}",
                    style = CampusText.Chip.copy(
                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else CampusColors.TextMuted
                    ),
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(appLocale()),
        style = CampusText.AnnouncementLabel.copy(color = CampusColors.TextMuted),
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun EmptySaved(filter: SavedFilter) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(R.drawable.campus_ic_bookmark),
            contentDescription = null,
            tint = CampusColors.Maroon,
            modifier = Modifier.size(40.dp)
        )
        Text(
            when (filter) {
                SavedFilter.POSTS -> appText("No saved posts yet", "Henüz kaydettiğin gönderi yok")
                SavedFilter.COMMENTS -> appText("No saved comments yet", "Henüz kaydettiğin yorum yok")
                SavedFilter.EVENTS -> appText("No saved events yet", "Henüz kaydettiğin etkinlik yok")
                SavedFilter.ALL -> appText("Nothing saved yet", "Henüz bir şey kaydetmedin")
            },
            style = CampusText.CompactTitle,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            appText("Tap the bookmark icon on posts, comments and events to see them here.", "Gönderi, yorum ve etkinliklerdeki yer imi ikonuna bas, burada görünsün."),
            style = CampusText.Meta,
            modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp)
        )
    }
}


// Big saved event card from the Figma frame: short photo, club, title,
// time + place on one line, description, attendees and "+ Katıl"
@Composable
private fun SavedEventCard(
    event: CampusEvent,
    isPending: Boolean,
    onClick: () -> Unit,
    onUnsave: () -> Unit,
    onJoin: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .clickable(onClick = onClick)
    ) {
        EventCover(event.coverImage, event.coverColors, Modifier.fillMaxWidth().height(104.dp)) {
            DateBadge(event.date, Modifier.padding(12.dp).align(Alignment.TopStart))
            BookmarkCircle(
                saved = true,
                enabled = !isPending,
                onClick = onUnsave,
                modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)
            )
        }
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp)) {
            Text(event.organizer, style = CampusText.Chip)
            Text(
                event.title,
                style = CampusText.CompactTitle.copy(fontSize = CampusText.CardTitle.fontSize * 0.95f),
                modifier = Modifier.padding(top = 4.dp)
            )
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconLine(
                    R.drawable.campus_ic_clock,
                    "${event.startTime.hhmm()}–${event.endTime.hhmm()}",
                    iconTint = CampusColors.Maroon
                )
                IconLine(
                    R.drawable.campus_ic_map_pin,
                    event.location,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            Text(
                event.description,
                style = CampusText.Body.copy(fontSize = CampusText.Meta.fontSize),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    appText("${event.attendeeCount} attending · ", "${event.attendeeCount} katılımcı · ") +
                        if (event.isFree) appText("Free", "Ücretsiz") else "${event.priceTl} ₺",
                    style = CampusText.Price,
                    modifier = Modifier.weight(1f)
                )
                JoinButton(event, isPending, onJoin)
            }
        }
    }
}

// Small saved event row: thumbnail left, club / title / date / place right
@Composable
private fun SavedEventRow(event: CampusEvent, onClick: () -> Unit, onUnsave: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(Modifier.width(88.dp).height(100.dp).clip(RoundedCornerShape(12.dp))) {
            EventCover(event.coverImage, event.coverColors, Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f).padding(start = 12.dp, top = 4.dp)) {
            Text(event.organizer, style = CampusText.Chip)
            Text(
                event.title,
                style = CampusText.CompactTitle.copy(fontSize = CampusText.Club.fontSize * 1.1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                "${event.date.format(DateTimeFormatter.ofPattern("d MMMM", appLocale()))} · ${event.startTime.hhmm()}",
                style = CampusText.Meta.copy(color = CampusColors.Maroon),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                event.location,
                style = CampusText.Price,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Icon(
            painterResource(R.drawable.campus_ic_bookmark_filled),
            contentDescription = appText("Remove from saved", "Kaydedilenlerden çıkar"),
            tint = CampusColors.Maroon,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onUnsave)
                .padding(4.dp)
                .size(18.dp)
        )
    }
}

// Saved comment, with the post it was written under for context
@Composable
private fun SavedCommentCard(post: Post, comment: Comment, onUnsave: () -> Unit, onOpen: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .clickable(onClick = onOpen)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ForumAvatar(comment.author.displayName, Modifier.size(36.dp), comment.author.id)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(comment.author.displayName, style = CampusText.CommentAuthor)
                Text(sampleText(comment.createdAt), style = CampusText.PostMeta)
            }
            Icon(
                painterResource(R.drawable.campus_ic_bookmark_filled),
                contentDescription = appText("Remove from saved", "Kaydedilenlerden çıkar"),
                tint = CampusColors.Maroon,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onUnsave)
                    .padding(6.dp)
                    .size(20.dp)
            )
        }
        Text(comment.content, style = CampusText.PostBody, modifier = Modifier.padding(top = 10.dp))
        // The post it belongs to
        Row(
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CampusColors.NumberBadge)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val image = post.demoImageRes
            if (image != null) {
                Image(
                    painterResource(image),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                )
            } else {
                ForumAvatar(post.author.displayName, Modifier.size(28.dp), post.author.id)
            }
            Column(Modifier.padding(start = 10.dp)) {
                Text(appText("Comment on ${post.author.displayName}'s post", "${post.author.displayName} gönderisine yorum"), style = CampusText.CommentAuthor)
                Text(
                    post.content,
                    style = CampusText.PostMeta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
