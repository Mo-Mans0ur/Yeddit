package com.example.yeddit.profilesettings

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
    modifier: Modifier = Modifier
) {
    FollowListScreen(
        title = "Following",
        headerText = if (following.size == 1) "Following 1 person" else "Following ${following.size} people",
        username = username,
        searchPlaceholder = "Search following",
        emptyText = "You are not following anyone yet",
        users = following,
        buttonLabel = { "Following" },
        onBackClick = onBackClick,
        onButtonClick = onUnfollowClick,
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