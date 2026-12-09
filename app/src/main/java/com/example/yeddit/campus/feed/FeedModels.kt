package com.example.yeddit.campus.feed

import androidx.annotation.DrawableRes

// Author of a post or comment. Clubs have no photo and show an icon instead.
data class FeedAuthor(
    val name: String,
    val subtitle: String,              // "İletişim Fak.", "Kulüp"
    @DrawableRes val avatar: Int? = null,
    @DrawableRes val clubIcon: Int? = null
)

data class FeedComment(
    val id: String,
    val author: FeedAuthor,
    val text: String,
    val timeLabel: String,             // "5 dk.", "1 sa."
    val isSaved: Boolean = false
)

data class FeedPost(
    val id: String,
    val author: FeedAuthor,
    val timeLabel: String,
    val text: String,
    @DrawableRes val image: Int? = null,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val comments: List<FeedComment> = emptyList(),
    // Comment count shown on the post; can be larger than the comments
    // loaded so far (like Reddit, only the latest ones are fetched)
    val commentCount: Int = comments.size
)

// Pinned "DUYURU" card at the top of the feed
data class FeedAnnouncement(
    val title: String,
    val body: String
)

data class Feed(
    val announcement: FeedAnnouncement?,
    val posts: List<FeedPost>
)
