package com.example.yeddit.profilesettings

import com.example.yeddit.auth.appText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun FollowingScreen(
    username: String,
    following: List<FollowUser> = emptyList(),
    onBackClick: () -> Unit = {},
    onUnfollowClick: (FollowUser) -> Unit = {},
    onUserClick: (FollowUser) -> Unit = {},
    ownerName: String = "",
    ownerId: String? = null,
    modifier: Modifier = Modifier
) {
    val followingLabel = appText("Following", "Takip ediliyor")
    FollowListScreen(
        title = appText("Following", "Takip edilenler"),
        headerText = appText(if (following.size == 1) "Following 1 person" else "Following ${following.size} people", "${following.size} kişi takip ediliyor"),
        username = username,
        searchPlaceholder = appText("Search following", "Takip edilenlerde ara"),
        emptyText = appText("You are not following anyone yet", "Henüz kimseyi takip etmiyorsun"),
        users = following,
        buttonLabel = { followingLabel },
        onBackClick = onBackClick,
        onButtonClick = onUnfollowClick,
        onUserClick = onUserClick,
        ownerName = ownerName,
        ownerId = ownerId,
        modifier = modifier
    )
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun FollowingScreenPreview() {
    MaterialTheme {
        FollowingScreen(username = "elifyilmaz", following = sampleFollowing)
    }
}