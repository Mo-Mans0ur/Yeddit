package com.example.yeddit.data.repository

import com.example.yeddit.data.model.Post

interface PostRepository {
    fun getPosts(): List<Post>
    fun toggleLike(postId: String)
    fun getLikers(postId: String): Set<String>
    fun addPost(post: Post)
    fun deletePost(postId: String)
    fun toggleSave(postId: String)
    fun reportPost(postId: String)
}
