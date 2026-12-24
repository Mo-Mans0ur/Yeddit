package com.example.yeddit.profilesettings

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
    modifier: Modifier = Modifier
) {
    FollowListScreen(
        title = "Followers",
        headerText = if (followers.size == 1) "1 follower" else "${followers.size} followers",
        username = username,
        searchPlaceholder = "Search followers",
        emptyText = "No followers yet",
        users = followers,
        buttonLabel = { if (it.isFollowing) "Following" else "Follow back" },
        onBackClick = onBackClick,
        onButtonClick = onToggleFollowClick,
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