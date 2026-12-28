package com.example.yeddit.data.model

data class Comment(
    val id: String,
    val postId: String,
    val author: User,
    val content: String,
    val createdAt: String,
    val savedByMe: Boolean = false,
    val imageUri: String? = null,
    val likeCount: Int = 0,
    val likedByMe: Boolean = false,
    val parentId: String? = null // set when this is a reply to another comment
)
