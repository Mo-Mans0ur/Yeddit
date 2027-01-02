package com.example.yeddit.social

import com.example.yeddit.data.repository.UserProfile
import com.example.yeddit.data.model.Category
import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.Post
import com.example.yeddit.data.model.User
import com.example.yeddit.data.repository.InMemoryPostRepository
import com.example.yeddit.data.repository.SocialRepository
import com.example.yeddit.notifications.NotificationKind
import com.example.yeddit.notifications.buildNotifications
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialTest {
    private var account = "session-1"
    private val social = SocialRepository({ account }, { "Student" })

    @Test
    fun follow_changesBothCounts() {
        val followers = social.followersOf("u1").size
        val following = social.followingOf(account).size
        social.toggleFollow("u1")
        assertTrue(social.isFollowing("u1"))
        assertEquals(followers + 1, social.followersOf("u1").size)
        assertEquals(following + 1, social.followingOf(account).size)
        social.toggleFollow("u1")
        assertEquals(followers, social.followersOf("u1").size)
    }

    @Test
    fun follows_areSeparatePerAccount() {
        social.toggleFollow("u1")
        account = "session-2"
        assertFalse(social.isFollowing("u1"))
    }

    @Test
    fun cannotFollowYourself() {
        val following = social.followingOf(account).size
        social.toggleFollow(account)
        assertEquals(following, social.followingOf(account).size)
    }

    @Test
    fun likeAndCommentOnMyPost_makeNotifications_butNotMyOwn() {
        var user = "a"
        val repository = InMemoryPostRepository { user }
        repository.addPost(Post("mine", User("a", "A"), "", "hello", Category.GENERAL, "now"))
        repository.toggleLike("mine")
        user = "b"
        repository.toggleLike("mine")
        val list = buildNotifications(
            me = "a",
            posts = repository.getPosts(),
            commentsByPostId = mapOf("mine" to listOf(
                Comment("1", "mine", User("a", "A"), "own", "now"),
                Comment("2", "mine", User("b", "B"), "hi", "now")
            )),
            likersOf = { id -> repository.getLikers(id).map { social.profile(it) } },
            followers = emptyList(),
            followedClubNames = emptySet(),
            events = emptyList()
        )
        assertEquals(listOf(NotificationKind.LIKE, NotificationKind.COMMENT), list.map { it.kind })
        assertTrue(list.all { it.actorId == "b" })
    }

    @Test
    fun changedProfileName_isUsedForTheAccount() {
        assertEquals(null, social.accountName(account))
        social.updateAccount(UserProfile(account, "New Name", "student"))
        assertEquals("New Name", social.accountName(account))
    }

    @Test
    fun search_findsPeopleAndTheTeamClub() {
        assertEquals(listOf("team-peker"), social.searchPeople("peker tulumcu").map { it.id })
        assertEquals(listOf("u2"), social.searchPeople("ece sahin").map { it.id })
        assertEquals(listOf("c7"), social.searchClubs("yeddit").map { it.id })
        assertEquals(4, social.followersOf("c7").size)
    }

    @Test
    fun onlyTheAuthorCanDeleteAPost() {
        var user = "a"
        val repository = InMemoryPostRepository { user }
        repository.addPost(Post("mine", User("a", "A"), "", "hello", Category.GENERAL, "now"))
        user = "b"
        repository.deletePost("mine")
        assertTrue(repository.getPosts().any { it.id == "mine" })
        user = "a"
        repository.deletePost("mine")
        assertFalse(repository.getPosts().any { it.id == "mine" })
    }

    @Test
    fun report_isPerUser_andNotForOwnPosts() {
        var user = "a"
        val repository = InMemoryPostRepository { user }
        repository.addPost(Post("p", User("a", "A"), "", "hello", Category.GENERAL, "now"))
        repository.reportPost("p")
        assertFalse(repository.getPosts().first { it.id == "p" }.reportedByMe)
        user = "b"
        repository.reportPost("p")
        assertTrue(repository.getPosts().first { it.id == "p" }.reportedByMe)
    }
}
