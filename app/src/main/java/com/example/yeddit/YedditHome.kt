package com.example.yeddit

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.platform.LocalContext
import com.example.yeddit.auth.appText
import com.example.yeddit.auth.session.SessionManager
import com.example.yeddit.notifications.NotificationCenter
import com.example.yeddit.notifications.NotificationsScreen
import com.example.yeddit.notifications.buildNotifications
import com.example.yeddit.profilesettings.LocalProfileRepository
import com.example.yeddit.profilesettings.toUserProfile
import com.example.yeddit.ui.photos.ProfilePhotos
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
import com.example.yeddit.profilesettings.UserFollowList
import com.example.yeddit.profilesettings.UserProfileScreen
import com.example.yeddit.profilesettings.toFollowUser
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.repository.DemoRepositories
import com.example.yeddit.ui.feed.FeedScreen
import com.example.yeddit.ui.feed.FeedViewModel
import com.example.yeddit.ui.feed.components.ForumBottomBar
import com.example.yeddit.ui.feed.components.ForumTheme
import com.example.yeddit.ui.feed.components.PostCard
import com.example.yeddit.ui.comments.CommentItem

private enum class HomeScreen { FEED, EVENTS, PROFILE, SAVED, NOTIFICATIONS, SETTINGS }

// App shell shown after login. Connects the team's modules:
//  - Ana sayfa, arama, gönderi paylaş, yanıt ver -> community feed (Fatih)
//  - Etkinlikler (calendar) and Kaydedilenler -> campus module (Peker)
//  - Profil and ayarlar -> profilesettings (ishtr)
@Composable
fun YedditHome(onLogout: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(HomeScreen.FEED) }
    // Screens under the current one. Settings, saved, notifications and events opened
    // from another screen go back to where they were opened.
    var previousScreens by rememberSaveable { mutableStateOf(emptyList<HomeScreen>()) }

    fun openOnTop(target: HomeScreen) {
        previousScreens = previousScreens + screen
        screen = target
    }

    // Used by the bottom bar, which starts from a main page again
    fun openTab(target: HomeScreen) {
        previousScreens = emptyList()
        screen = target
    }

    fun openSettings() = openOnTop(HomeScreen.SETTINGS)
    // Which page of the feed to open ("feed", "search", "create") when coming
    // back from another module through the bottom bar
    var feedPage by rememberSaveable { mutableStateOf("feed") }
    var openEventId by rememberSaveable { mutableStateOf<String?>(null) }
    // True when the event was opened from search or a notification, not from the events page
    var eventFromOutside by rememberSaveable { mutableStateOf(false) }

    val feedViewModel: FeedViewModel = viewModel()
    val eventsViewModel: EventsViewModel = viewModel()

    // Goes up when a new feed page is requested, so an old scroll position is not restored for it
    var feedVisit by rememberSaveable { mutableIntStateOf(0) }

    fun openFeed(page: String) {
        feedPage = page
        feedVisit++
        openTab(HomeScreen.FEED)
    }

    fun goBack() {
        val previous = previousScreens.lastOrNull()
        if (previous == null) openFeed("feed")
        else {
            previousScreens = previousScreens.dropLast(1)
            screen = previous
        }
    }

    fun openEventFromOutside(eventId: String) {
        openEventId = eventId
        eventFromOutside = true
        openOnTop(HomeScreen.EVENTS)
    }

    fun closeEvent() {
        openEventId = null
        if (eventFromOutside) {
            eventFromOutside = false
            goBack()
        }
    }

    // Saved photos and profile of the logged-in account
    val context = LocalContext.current
    remember { ProfilePhotos.initialize(context); true }
    val social = DemoRepositories.social
    LaunchedEffect(Unit) {
        SessionManager.instance.getUser()?.let { user ->
            social.updateAccount(LocalProfileRepository(context).getProfile(user).toUserProfile())
        }
    }
    // Recompose after follow / unfollow, and show a changed profile name in posts and comments
    val socialVersion = social.version.intValue
    LaunchedEffect(socialVersion) { feedViewModel.refreshData() }

    val me = feedViewModel.currentUser.id
    val eventsState by eventsViewModel.uiState.collectAsState()
    val notifications = buildNotifications(
        me = me,
        posts = feedViewModel.uiState.posts,
        commentsByPostId = feedViewModel.uiState.commentsByPostId,
        likersOf = { postId -> feedViewModel.getLikers(postId).map { social.profile(it) } },
        followers = social.followersOf(me),
        followedClubNames = social.followingOf(me).filter { it.isClub }.map { it.name }.toSet(),
        events = eventsState.events
    )
    val hasUnread = notifications.any { !NotificationCenter.isRead(me, it.id) }

    // Profiles of other students and clubs, opened on top of the current screen.
    // Each entry is a profile id, "followers:<id>" / "following:<id>" for its lists,
    // or "post:<post id>:<comment id>" for a single post. Back returns to the previous entry.
    var profileStack by rememberSaveable { mutableStateOf(emptyList<String>()) }

    fun openProfile(userId: String) {
        if (userId == me) {
            profileStack = emptyList()
            openTab(HomeScreen.PROFILE)
        } else {
            profileStack = profileStack + userId
        }
    }

    fun openPost(postId: String, commentId: String = "") { profileStack = profileStack + "post:$postId:$commentId" }
    fun openComment(comment: Comment) = openPost(comment.postId, comment.id)

    // Keeps the scroll position and open post of a screen while a profile is on top of it
    val stateHolder = rememberSaveableStateHolder()

    val top = profileStack.lastOrNull()
    if (top != null) {
        val back = { profileStack = profileStack.dropLast(1) }
        BackHandler { back() }
        if (top.startsWith("post:")) {
            val (_, postId, commentId) = top.split(":")
            stateHolder.SaveableStateProvider("post-${profileStack.size}-$postId") {
                FeedScreen(
                    viewModel = feedViewModel,
                    startPostId = postId,
                    onOpenProfile = { openProfile(it) },
                    onClose = { back() },
                    onSearchTag = { profileStack = emptyList(); openFeed("search") },
                    highlightCommentId = commentId.ifEmpty { null }
                )
            }
            return
        }
        val userId = top.substringAfter(":")
        val profile = social.profile(userId)
        if (top.contains(":")) {
            val showFollowers = top.startsWith("followers:")
            UserFollowList(
                title = if (showFollowers) appText("Followers", "Takipçiler") else appText("Following", "Takip edilenler"),
                owner = profile,
                users = if (showFollowers) social.followersOf(userId) else social.followingOf(userId),
                myId = me,
                isFollowing = { social.isFollowing(it) },
                onBack = back,
                onToggleFollow = { social.toggleFollow(it) },
                onOpenProfile = { openProfile(it) }
            )
        } else {
            val state = feedViewModel.uiState
            stateHolder.SaveableStateProvider("profile-${profileStack.size}-$userId") {
                UserProfileScreen(
                    profile = profile,
                    isFollowing = social.isFollowing(userId),
                    followsYou = social.followsMe(userId),
                    followerCount = social.followersOf(userId).size,
                    followingCount = social.followingOf(userId).size,
                    posts = state.posts.filter { it.author.id == userId },
                    comments = state.commentsByPostId.values.flatten().filter { it.author.id == userId },
                    onBack = back,
                    onToggleFollow = { social.toggleFollow(userId) },
                    onFollowersClick = { profileStack = profileStack + "followers:$userId" },
                    onFollowingClick = { profileStack = profileStack + "following:$userId" },
                    onOpenPost = { openPost(it) },
                    onOpenComment = { openComment(it) },
                    onLikeComment = { feedViewModel.toggleCommentLike(it) },
                    replyCountOf = { id -> state.commentsByPostId.values.flatten().count { it.parentId == id } },
                    onLike = { feedViewModel.toggleLike(it) },
                    onSave = { feedViewModel.toggleSave(it) },
                    onReport = { feedViewModel.reportPost(it) }
                )
            }
        }
        return
    }

    stateHolder.SaveableStateProvider("screen-$screen-$feedVisit") {
        when (screen) {
            HomeScreen.FEED -> FeedScreen(
                viewModel = feedViewModel,
                startPage = feedPage,
                onEvents = { openTab(HomeScreen.EVENTS) },
                onProfile = { openTab(HomeScreen.PROFILE) },
                onSettings = { openSettings() },
                onBookmarks = { openOnTop(HomeScreen.SAVED) },
                onNotifications = { openOnTop(HomeScreen.NOTIFICATIONS) },
                hasUnread = hasUnread,
                events = eventsState.events,
                onOpenEvent = { openEventFromOutside(it) },
                onOpenProfile = { openProfile(it) }
            )

            HomeScreen.EVENTS -> CampusTheme {
                BackHandler(enabled = openEventId == null) { openFeed("feed") }
                val eventId = openEventId
                if (eventId != null) {
                    BackHandler { closeEvent() }
                    EventDetailScreen(
                        eventId = eventId,
                        viewModel = eventsViewModel,
                        onBack = { closeEvent() },
                        modifier = Modifier.statusBarsPadding()
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(CampusColors.Background)) {
                        Column(Modifier.fillMaxSize().statusBarsPadding()) {
                            YedditHeader(
                                title = "", // no title in Figma
                                onSettingsClick = { openSettings() },
                                hasUnread = hasUnread,
                                onBookmarkClick = { openOnTop(HomeScreen.SAVED) },
                                onNotificationsClick = { openOnTop(HomeScreen.NOTIFICATIONS) }
                            )
                            EventsScreen(
                                onEventClick = { openEventId = it.id },
                                viewModel = eventsViewModel,
                                bottomPadding = 96.dp
                            )
                        }
                        ForumBottomBar(
                            selected = "events",
                            userId = me,
                            onSelect = { route ->
                                when (route) {
                                    "events" -> Unit
                                    "profile" -> openTab(HomeScreen.PROFILE)
                                    else -> openFeed(route)
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        )
                    }
                }
            }

            HomeScreen.SAVED -> CampusTheme {
                BackHandler(enabled = openEventId == null) { goBack() }
                val eventId = openEventId
                if (eventId != null) {
                    BackHandler { closeEvent() }
                    EventDetailScreen(
                        eventId = eventId,
                        viewModel = eventsViewModel,
                        onBack = { closeEvent() },
                        modifier = Modifier.statusBarsPadding()
                    )
                } else {
                    SavedScreen(
                        eventsViewModel = eventsViewModel,
                        feedViewModel = feedViewModel,
                        onBack = { goBack() },
                        hasUnread = hasUnread,
                        onEventClick = { openEventId = it.id },
                        onOpenPost = { openPost(it) },
                        onOpenComment = { openComment(it) },
                        onOpenProfile = { openProfile(it) },
                        onSettings = { openSettings() },
                        onNotifications = { openOnTop(HomeScreen.NOTIFICATIONS) },
                        modifier = Modifier.statusBarsPadding()
                    )
                }
            }

            HomeScreen.NOTIFICATIONS -> CampusTheme {
                BackHandler { goBack() }
                NotificationsScreen(
                    notifications = notifications,
                    isRead = { NotificationCenter.isRead(me, it) },
                    onOpen = { n ->
                        NotificationCenter.markRead(me, n.id)
                        val event = n.event
                        val postId = n.postId
                        when {
                            event != null -> openEventFromOutside(event.id)
                            postId != null -> openPost(postId, n.commentId.orEmpty())
                            n.actorId.isNotEmpty() -> openProfile(n.actorId)
                        }
                    },
                    onMarkAllRead = { notifications.forEach { NotificationCenter.markRead(me, it.id) } },
                    onBack = { goBack() },
                    onSettings = { openSettings() },
                    onBookmarks = { openOnTop(HomeScreen.SAVED) },
                    modifier = Modifier.statusBarsPadding()
                )
            }

            HomeScreen.PROFILE, HomeScreen.SETTINGS -> {
                val startInSettings = screen == HomeScreen.SETTINGS
                val onExit: () -> Unit = { goBack() }
                BackHandler(onBack = onExit)
                ProfileSettingsNavHost(
                    onLogout = onLogout,
                    startInSettings = startInSettings,
                    onExit = onExit,
                    modifier = Modifier.fillMaxSize().statusBarsPadding(),
                    // Followers / following of the logged-in account from the social repository
                    followers = social.followersOf(me).mapIndexed { i, u -> u.toFollowUser(i, social.isFollowing(u.id)) },
                    following = social.followingOf(me).mapIndexed { i, u -> u.toFollowUser(i, true) },
                    onToggleFollow = { social.toggleFollow(it.userId) },
                    onUnfollow = { social.toggleFollow(it.userId) },
                    onOpenProfile = { openProfile(it) },
                    // Posts / Comments tabs show what the logged-in user shared in the feed
                    profileTabContent = { tab ->
                        val state = feedViewModel.uiState
                        if (tab == 0) {
                            val myPosts = state.posts.filter { it.author.id == me }
                            if (myPosts.isEmpty()) item { ProfileEmpty(appText("No posts yet", "Henüz gönderin yok")) }
                            items(myPosts, key = { it.id }) { post ->
                                ForumTheme {
                                    PostCard(
                                        post = post,
                                        onLikeClick = { feedViewModel.toggleLike(post.id) },
                                        onCommentsClick = { openPost(post.id) },
                                        onSaveClick = { feedViewModel.toggleSave(post.id) },
                                        onDelete = { feedViewModel.deletePost(post.id) },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else {
                            val myComments = state.commentsByPostId.values.flatten().filter { it.author.id == me }
                            if (myComments.isEmpty()) item { ProfileEmpty(appText("No comments yet", "Henüz yorumun yok")) }
                            items(myComments, key = { it.id }) { comment ->
                                CommentItem(
                                    comment = comment,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                        .clickable { openComment(comment) },
                                    onLike = { feedViewModel.toggleCommentLike(comment.id) },
                                    onDelete = { feedViewModel.deleteComment(comment.id) },
                                    replyCount = state.commentsByPostId.values.flatten().count { it.parentId == comment.id }
                                )
                            }
                        }
                        item { Spacer(Modifier.height(96.dp)) } // room for the bottom bar
                    },
                    bottomBar = {
                        ForumBottomBar(
                            selected = "profile",
                            userId = me,
                            onSelect = { route ->
                                when (route) {
                                    "profile" -> Unit
                                    "events" -> openTab(HomeScreen.EVENTS)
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
}

@Composable
private fun ProfileEmpty(text: String) {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Text(text, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
