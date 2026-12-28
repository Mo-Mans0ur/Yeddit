package com.example.yeddit.notifications

import androidx.compose.runtime.mutableStateMapOf
import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.Post
import com.example.yeddit.data.repository.UserProfile
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class NotificationKind { LIKE, COMMENT, REPLY, FOLLOW, EVENT_REMINDER, NEW_EVENT }

data class AppNotification(
    val id: String,
    val kind: NotificationKind,
    val actorId: String = "",
    val actorName: String = "",
    val quote: String? = null,
    val postId: String? = null,
    val commentId: String? = null,
    val event: CampusEvent? = null,
    val daysLeft: Int = 0,
    val isToday: Boolean = true
)

// Builds the list from what really happened in the app: likes and comments on the
// user's posts, new followers, upcoming saved / joined events and new club events.
// Pure function, so it does not need Android to be tested.
fun buildNotifications(
    me: String,
    posts: List<Post>,
    commentsByPostId: Map<String, List<Comment>>,
    likersOf: (String) -> List<UserProfile>,
    followers: List<UserProfile>,
    followedClubNames: Set<String>,
    events: List<CampusEvent>,
    today: LocalDate = LocalDate.now()
): List<AppNotification> {
    val myPosts = posts.filter { it.author.id == me }
    val likes = myPosts.flatMap { post ->
        likersOf(post.id).filter { it.id != me }.map { person ->
            AppNotification("like-${post.id}-${person.id}", NotificationKind.LIKE, person.id, person.name,
                quote = post.content, postId = post.id)
        }
    }
    val comments = myPosts.flatMap { post ->
        commentsByPostId[post.id].orEmpty().filter { it.author.id != me }.map { comment ->
            AppNotification("comment-${comment.id}", NotificationKind.COMMENT, comment.author.id,
                comment.author.displayName, quote = comment.content, postId = post.id, commentId = comment.id)
        }
    }
    // Answers to the user's comments under other people's posts
    val allComments = commentsByPostId.values.flatten()
    val myCommentIds = allComments.filter { it.author.id == me }.map { it.id }.toSet()
    val replies = allComments
        .filter { it.parentId in myCommentIds && it.author.id != me && myPosts.none { post -> post.id == it.postId } }
        .map {
            AppNotification("reply-${it.id}", NotificationKind.REPLY, it.author.id, it.author.displayName,
                quote = it.content, postId = it.postId, commentId = it.id)
        }
    val reminders = events.filter { it.isSaved || it.isJoined }.mapNotNull { event ->
        val days = ChronoUnit.DAYS.between(today, event.date).toInt()
        if (days !in 0..3) null
        else AppNotification("reminder-${event.id}", NotificationKind.EVENT_REMINDER, event = event, daysLeft = days)
    }.sortedBy { it.daysLeft }
    val follows = followers.map {
        AppNotification("follow-${it.id}", NotificationKind.FOLLOW, it.id, it.name)
    }
    val clubEvents = events.filter { it.organizer in followedClubNames && !it.date.isBefore(today) }.map {
        AppNotification("event-${it.id}", NotificationKind.NEW_EVENT, actorName = it.organizer, event = it, isToday = false)
    }
    return likes + comments + replies + reminders + follows + clubEvents
}

// Remembers which notifications each account has already opened
object NotificationCenter {
    private val read = mutableStateMapOf<String, Boolean>()
    fun isRead(userId: String, id: String) = read["$userId|$id"] == true
    fun markRead(userId: String, id: String) { read["$userId|$id"] = true }
}
