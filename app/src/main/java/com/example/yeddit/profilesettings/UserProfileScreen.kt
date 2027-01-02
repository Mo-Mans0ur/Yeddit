package com.example.yeddit.profilesettings

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import com.example.yeddit.R
import com.example.yeddit.BackButtonArrow
import com.example.yeddit.BackButtonRed
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent
import com.example.yeddit.auth.appText
import com.example.yeddit.auth.sampleText
import com.example.yeddit.ui.photos.ProfilePhotos
import com.example.yeddit.ui.photos.UriImage
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.Post
import com.example.yeddit.data.repository.UserProfile
import com.example.yeddit.ui.comments.CommentItem
import com.example.yeddit.ui.feed.components.ForumAvatar
import com.example.yeddit.ui.feed.components.ForumBg
import com.example.yeddit.ui.feed.components.ForumTheme
import com.example.yeddit.ui.feed.components.PostCard

// Profile page of another student or club, opened from a post, comment or search result.
// Same layout as the user's own profile, with a Follow button instead of Edit profile.
@Composable
fun UserProfileScreen(
    profile: UserProfile,
    isFollowing: Boolean,
    followsYou: Boolean,
    followerCount: Int,
    followingCount: Int,
    posts: List<Post>,
    comments: List<Comment>,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onFollowersClick: () -> Unit,
    onFollowingClick: () -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenComment: (Comment) -> Unit,
    onLikeComment: (String) -> Unit,
    replyCountOf: (String) -> Int,
    onLike: (String) -> Unit,
    onSave: (String) -> Unit,
    onReport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable(profile.id) { mutableIntStateOf(0) }
    val tabs = listOf(appText("Posts", "Gönderiler"), appText("Comments", "Yorumlar"))

    Column(modifier.fillMaxSize().background(ForumBg).statusBarsPadding()) {
    // Top bar from the Figma profile frame: back button and "Profil"
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(BackButtonRed).clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.campus_ic_chevron_left), appText("Back", "Geri"), tint = BackButtonArrow, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(appText("Profile", "Profil"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item { Header(profile) }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                val label = when {
                    isFollowing && profile.isClub -> appText("Joined", "Katıldın")
                    isFollowing -> appText("Following", "Takip ediliyor")
                    profile.isClub -> appText("Join", "Katıl")
                    followsYou -> appText("Follow back", "Sen de onu takip et")
                    else -> appText("Follow", "Takip et")
                }
                Surface(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(50),
                    color = AppButton,
                    border = null
                ) {
                    Text(label, color = Color.White,
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(sampleText(profile.name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("@${profile.username}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (followsYou && !profile.isClub) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            appText("Follows you", "Seni takip ediyor"),
                            style = MaterialTheme.typography.labelSmall,
                            color = AppAccent,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(themed(Color(0xFFF8E3E8), DarkPalette.Chip)).padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (profile.department.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    DepartmentLine(sampleText(profile.department), showIcon = !profile.isClub)
                }
                // Clubs only show how many members they have, not who they are
                if (profile.isClub) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (followerCount == 1) appText("1 member", "1 üye") else appText("$followerCount members", "$followerCount üye"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (profile.bio.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(sampleText(profile.bio), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (!profile.isClub) {
            item {
                Stats(followerCount, followingCount, onFollowersClick, onFollowingClick,
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(primary = AppAccent)) {
                TabRow(selectedTabIndex = selectedTab, containerColor = ForumBg) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = selectedTab == index, onClick = { selectedTab = index },
                            selectedContentColor = AppAccent, unselectedContentColor = AppAccent,
                            text = { Text(title) })
                    }
                }
            }
        }
        if (selectedTab == 0) {
            if (posts.isEmpty()) item { Empty(appText("No posts yet", "Henüz gönderi yok")) }
            items(posts, key = { "up-${it.id}" }) { post ->
                ForumTheme {
                    PostCard(
                        post = post,
                        onLikeClick = { onLike(post.id) },
                        onCommentsClick = { onOpenPost(post.id) },
                        onSaveClick = { onSave(post.id) },
                        onReport = { onReport(post.id) },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            if (comments.isEmpty()) item { Empty(appText("No comments yet", "Henüz yorum yok")) }
            items(comments, key = { "uc-${it.id}" }) { comment ->
                CommentItem(
                    comment = comment,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).clickable { onOpenComment(comment) },
                    onLike = { onLikeComment(comment.id) },
                    replyCount = replyCountOf(comment.id)
                )
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
    }
}

@Composable
private fun Header(profile: UserProfile) {
    val avatarSize = 88.dp
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(130.dp).background(AppButton)) {
            // Photo picked on this phone first, then the sample cover
            val picked = ProfilePhotos.cover(profile.id)
            if (picked != null) UriImage(picked, null, Modifier.fillMaxSize())
            else profile.cover?.let {
                Image(painterResource(it), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Box(
            Modifier.align(Alignment.BottomStart).padding(start = 16.dp).offset(y = avatarSize / 2)
                .size(avatarSize).clip(CircleShape).border(3.dp, ForumBg, CircleShape)
        ) {
            ForumAvatar(profile.name, Modifier.size(avatarSize), profile.id)
        }
    }
}

@Composable
private fun Stats(followers: Int, following: Int, onFollowers: () -> Unit, onFollowing: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(8.dp)
    Row(modifier.width(IntrinsicSize.Max).height(IntrinsicSize.Min).clip(shape).background(AppSurface).border(1.dp, AppAccent, shape)) {
        StatItem(followers, appText("Followers", "Takipçi"), onFollowers, Modifier.weight(1f))
        Box(Modifier.fillMaxHeight().width(1.dp).background(AppAccent))
        StatItem(following, appText("Following", "Takip edilen"), onFollowing, Modifier.weight(1f))
    }
}

@Composable
private fun StatItem(count: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.clickable(onClick = onClick).padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(count.toString(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AppAccent, textAlign = TextAlign.Center)
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = AppAccent, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Empty(text: String) {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Followers / following list of any profile, using the same list design as the own profile
@Composable
fun UserFollowList(
    title: String,
    owner: UserProfile,
    users: List<UserProfile>,
    myId: String,
    isFollowing: (String) -> Boolean,
    onBack: () -> Unit,
    onToggleFollow: (String) -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val followingLabel = appText("Following", "Takip ediliyor")
    val followLabel = appText("Follow", "Takip et")
    val youLabel = appText("You", "Sen")
    FollowListScreen(
        title = title,
        headerText = sampleText(owner.name) + " · " + users.size,
        username = owner.username,
        searchPlaceholder = appText("Search", "Ara"),
        emptyText = appText("Nobody here yet", "Henüz kimse yok"),
        users = users.mapIndexed { i, user -> user.toFollowUser(i, isFollowing(user.id)) },
        buttonLabel = { if (it.userId == myId) youLabel else if (it.isFollowing) followingLabel else followLabel },
        onBackClick = onBack,
        onButtonClick = { onToggleFollow(it.userId) },
        onUserClick = { onOpenProfile(it.userId) },
        ownerName = owner.name,
        ownerId = owner.id
    )
}

fun UserProfile.toFollowUser(index: Int, following: Boolean) =
    FollowUser(index, name, department, username, following, id)
