package com.example.yeddit.data.repository

import com.example.yeddit.data.model.User

object DemoRepositories {
    val currentUser = User("me", "Elif Yılmaz")
    val posts: PostRepository = InMemoryPostRepository()
    val comments: CommentRepository = InMemoryCommentRepository()
}
