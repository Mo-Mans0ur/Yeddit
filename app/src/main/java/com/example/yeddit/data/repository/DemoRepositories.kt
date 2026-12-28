package com.example.yeddit.data.repository
import com.example.yeddit.auth.session.SessionManager
import com.example.yeddit.data.model.User
object DemoRepositories {
    // The logged-in user from the session (no demo person / photo)
    val currentUser: User
        get() = SessionManager.instance.currentUser.value
            ?.let { User("session-${it.id}", it.fullName) }
            ?: User("me", "Sen")
    val posts: PostRepository = InMemoryPostRepository { currentUser.id }
    val comments: CommentRepository = InMemoryCommentRepository { currentUser.id }
    val social = SocialRepository({ currentUser.id }, { currentUser.displayName })
}
