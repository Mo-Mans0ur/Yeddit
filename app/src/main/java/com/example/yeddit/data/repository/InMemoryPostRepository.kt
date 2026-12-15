package com.example.yeddit.data.repository

import com.example.yeddit.data.model.*

class InMemoryPostRepository : PostRepository {
    private val posts = mutableListOf(
        Post("p1", User("u1", "Ahmet Faruk Aydın"), "", 
            "Kütüphanede sessiz çalışmak için en sevdiğiniz kat hangisi? 📚",
            Category.COURSES, "24 dk.", likeCount = 32,
            tags = listOf("VizeHaftası", "Kütüphane"), authorSubtitle = "İletişim Fak."),

    )
    override fun getPosts() = posts.toList()
    override fun addPost(post: Post) { posts.add(0, post) }
    override fun toggleLike(postId: String) {
        val i = posts.indexOfFirst { it.id == postId }
        if (i < 0) return
        val p = posts[i]
        posts[i] = p.copy(likedByMe = !p.likedByMe,
            likeCount = (p.likeCount + if (p.likedByMe) -1 else 1).coerceAtLeast(0))
    }
}
