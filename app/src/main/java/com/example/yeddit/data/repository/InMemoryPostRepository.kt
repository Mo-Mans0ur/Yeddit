package com.example.yeddit.data.repository

import com.example.yeddit.data.model.*

class InMemoryPostRepository : PostRepository {
    private val posts = mutableListOf(
        Post(
            "p1", User("u1", "Ahmet Faruk Aydın"), "",
            "Kütüphanede sessiz çalışmak için en sevdiğiniz kat hangisi? 📚",
            Category.COURSES, "24 dk.", likeCount = 32,
            tags = listOf("VizeHaftası", "Kütüphane"), authorSubtitle = "İletişim Fak."
        ),
        Post(
            "p2", User("u2", "Fotoğraf Kulübü"), "", "",
            Category.EVENTS, "1 sa.", likeCount = 32,
            tags = listOf("Fotoğraf", "Kampüs"), demoPhoto = true, authorSubtitle = "Kulüp"
        ),
        Post(
            "p3",
            User("u3", "Zeynep Kaya"),
            "",
            "Bu hafta kampüste hangi etkinliklere gidiyorsunuz?",
            Category.EVENTS,
            "24 dk.",
            likeCount = 8,
            tags = listOf("Etkinlik"),
            authorSubtitle = "İletişim Fak."
        ),
        Post(
            "p4",
            User("u4", "Deniz"),
            "Kotlin hakkında",
            "ViewModel kullanımı hakkında öneriniz var mı?",
            Category.QUESTIONS,
            "Dün",
            likeCount = 5,
            tags = listOf("Kotlin", "Yazılım")
        )
    )

    override fun getPosts() = posts.toList()
    override fun addPost(post: Post) {
        posts.add(0, post)
    }

    override fun toggleLike(postId: String) {
        val i = posts.indexOfFirst { it.id == postId }
        if (i < 0) return
        val p = posts[i]
        posts[i] = p.copy(
            likedByMe = !p.likedByMe,
            likeCount = (p.likeCount + if (p.likedByMe) -1 else 1).coerceAtLeast(0)
        )
    }
}
