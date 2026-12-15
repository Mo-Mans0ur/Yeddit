package com.example.yeddit.data.model

data class Post(
    val id: String,
    val author: User,
    val title: String,
    val content: String,
    val category: Category,
    val createdAt: String,
    val likeCount: Int = 0,
    val likedByMe: Boolean = false,
    val commentCount: Int = 0,
    val tags: List<String> = emptyList(),
    val commentsEnabled: Boolean = true,
    val imageUri: String? = null,
    val demoPhoto: Boolean = false,
    val authorSubtitle: String = ""
)
