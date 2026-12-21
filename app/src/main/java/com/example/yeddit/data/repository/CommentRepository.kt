package com.example.yeddit.data.repository

import com.example.yeddit.data.model.Comment
import com.example.yeddit.data.model.User

interface CommentRepository {
    fun getComments(postId: String): List<Comment>
    fun addComment(postId: String, author: User, content: String)
    fun toggleSave(commentId: String)
}
