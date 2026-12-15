package com.example.yeddit.data.repository

import com.example.yeddit.R
import com.example.yeddit.data.model.*

class InMemoryPostRepository : PostRepository {
    private val posts = mutableListOf(
        Post("p1", User("u1", "Ahmet Faruk Aydın"), "", 
            "Kütüphanede sessiz çalışmak için en sevdiğiniz kat hangisi? 📚",
            Category.COURSES, "24 dk.", likeCount = 32,
            tags = listOf("VizeHaftası", "Kütüphane"), authorSubtitle = "İletişim Fak.", savedByMe = true),
        // Sample posts from the Figma "forum" frame
        Post("p2", User("c1", "Fotoğraf Kulübü"), "",
            "Sonbahar yürüyüşünden ilk kareler. Cumartesi yine buradayız!",
            Category.EVENTS, "1 sa.", likeCount = 32,
            tags = listOf("fotoğraf", "kampüs"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_post_building),
        Post("p3", User("u3", "Zeynep Kaya"), "",
            "Vize haftası için çalışma grubu kuruyoruz, istatistik dersi alan var mı?",
            Category.COURSES, "24 dk", likeCount = 18,
            tags = listOf("VizeHaftası"), authorSubtitle = "İletişim Fak."),
        Post("p4", User("c2", "Müzik Kulübü"), "",
            "Akustik kampüs buluşması için sahne listesi doldu! Dinlemeye herkesi bekliyoruz 🎸",
            Category.EVENTS, "3 sa.", likeCount = 87,
            tags = listOf("müzik"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_concert),

    )
    override fun getPosts() = posts.toList()
    override fun addPost(post: Post) { posts.add(0, post) }
    override fun toggleSave(postId: String) {
        val i = posts.indexOfFirst { it.id == postId }
        if (i >= 0) posts[i] = posts[i].copy(savedByMe = !posts[i].savedByMe)
    }
    override fun toggleLike(postId: String) {
        val i = posts.indexOfFirst { it.id == postId }
        if (i < 0) return
        val p = posts[i]
        posts[i] = p.copy(likedByMe = !p.likedByMe,
            likeCount = (p.likeCount + if (p.likedByMe) -1 else 1).coerceAtLeast(0))
    }
}
