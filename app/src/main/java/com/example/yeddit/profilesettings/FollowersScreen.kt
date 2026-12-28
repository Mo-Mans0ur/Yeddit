package com.example.yeddit.profilesettings

import com.example.yeddit.auth.appText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun FollowersScreen(
    username: String,
    followers: List<FollowUser> = emptyList(),
    onBackClick: () -> Unit = {},
    onToggleFollowClick: (FollowUser) -> Unit = {},
    onUserClick: (FollowUser) -> Unit = {},
    ownerName: String = "",
    ownerId: String? = null,
    modifier: Modifier = Modifier
) {
    val followingLabel = appText("Following", "Takip ediliyor")
    val followBackLabel = appText("Follow back", "Sen de onu takip et")
    FollowListScreen(
        title = appText("Followers", "Takipçiler"),
        headerText = appText(if (followers.size == 1) "1 follower" else "${followers.size} followers", "${followers.size} takipçi"),
        username = username,
        searchPlaceholder = appText("Search followers", "Takipçilerde ara"),
        emptyText = appText("No followers yet", "Henüz takipçi yok"),
        users = followers,
        buttonLabel = { if (it.isFollowing) followingLabel else followBackLabel },
        onBackClick = onBackClick,
        onButtonClick = onToggleFollowClick,
        onUserClick = onUserClick,
        ownerName = ownerName,
        ownerId = ownerId,
        modifier = modifier
    )
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun FollowersScreenPreview() {
    MaterialTheme {
        FollowersScreen(username = "elifyilmaz", followers = sampleFollowers)
    }
}