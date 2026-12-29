package com.example.yeddit.data.repository

import com.example.yeddit.R
import com.example.yeddit.data.model.*

// Likes and bookmarks are kept per user, so every account sees only its own.
class InMemoryPostRepository(
    private val currentUserId: () -> String = { "me" }
) : PostRepository {
    private val posts = mutableListOf(
        Post("t0", User("team-peker", "Peker Tulumcu"), "",
            "Engin hocamıza selamlar 👋 Dönem boyunca verdiğiniz emek için çok teşekkür ederiz hocam. " +
                "Dönemin başında boş bir ekranla başladık, bugün elimizde çalışan bir uygulama var. İyi ki bu dersi sizden aldık 🙏",
            Category.GENERAL, "5 dk.", likeCount = 128,
            tags = listOf("ACM431", "Yeddit"), authorSubtitle = "ACM431 · Yeddit ekibi",
            demoImageRes = R.drawable.gallery_01_faculty),
        Post("t1", User("team-peker", "Peker Tulumcu"), "",
            "Etkinlikler sayfası hazır! Takvimden 4-5 Ocak'a bir bakın, ACM431 sunumları orada 👀",
            Category.EVENTS, "12 dk.", likeCount = 41,
            tags = listOf("ACM431", "Yeddit"), authorSubtitle = "ACM431 · Yeddit ekibi",
            demoImageRes = R.drawable.campus_event_acm1),
        Post("n1", User("u5", "Mert Demir"), "",
            "Yemekhanede bugün mantı var, sıra şimdiden kapıya dayandı 😅",
            Category.GENERAL, "18 dk.", likeCount = 64,
            tags = listOf("yemekhane"), authorSubtitle = "Bilgisayar Müh."),
        Post("p1", User("u1", "Ahmet Faruk Aydın"), "",
            "Kütüphanede sessiz çalışmak için en sevdiğiniz kat hangisi? 📚",
            Category.COURSES, "24 dk.", likeCount = 32,
            tags = listOf("VizeHaftası", "Kütüphane"), authorSubtitle = "İletişim Fak."),
        Post("n2", User("c3", "Sinema Kulübü"), "",
            "Yarın akşam film gecesi! Dev perde, patlamış mısırlar bizden 🍿",
            Category.EVENTS, "35 dk.", likeCount = 58,
            tags = listOf("sinema", "kampüs"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_film),
        Post("y1", User("c7", "Yeddit Team"), "",
            "Yeddit'i deneyen herkese teşekkürler! Önerilerini bu gönderinin altına yazabilirsin 💬",
            Category.GENERAL, "30 dk.", likeCount = 46,
            tags = listOf("Yeddit"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_acm2),
        Post("t2", User("team-fatih", "Fatih Tunç"), "",
            "Ana sayfa ve arama ekranları tamam. Bir gönderi paylaşıp deneyin, hata görürseniz yorumlara yazın 🙏",
            Category.GENERAL, "40 dk.", likeCount = 27,
            tags = listOf("Yeddit"), authorSubtitle = "ACM431 · Yeddit ekibi"),
        Post("n3", User("u4", "Elif Yılmaz"), "",
            "Lineer cebir finali için özet notlarımı paylaşabilirim, isteyen yorum yazsın 📒",
            Category.COURSES, "50 dk.", likeCount = 73,
            tags = listOf("Math221", "final"), authorSubtitle = "Bilgisayar Müh."),
        Post("t3", User("team-mo", "Mo Mansour"), "",
            "Who else is joining the ACM431 app competition? We're shipping Yeddit 🚀",
            Category.QUESTIONS, "1 sa.", likeCount = 35,
            tags = listOf("ACM431"), authorSubtitle = "ACM431 · Yeddit ekibi",
            demoImageRes = R.drawable.campus_event_trophy),
        Post("p2", User("c1", "Fotoğraf Kulübü"), "",
            "Sonbahar yürüyüşünden ilk kareler. Cumartesi yine buradayız!",
            Category.EVENTS, "1 sa.", likeCount = 32,
            tags = listOf("fotoğraf", "kampüs"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.gallery_03_lawn),
        Post("n4", User("c4", "Yazılım Kulübü"), "",
            "Jetpack Compose atölyesinde son 3 kişilik yer kaldı, laptopunu kapan gelsin 💻",
            Category.EVENTS, "1 sa.", likeCount = 44,
            tags = listOf("android", "atölye"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_compose),
        Post("n5", User("u2", "Ece Şahin"), "",
            "Kütüphane 2. katta beyaz kılıflı bir kulaklık unuttum, bulan oldu mu? 🎧",
            Category.QUESTIONS, "2 sa.", likeCount = 12,
            tags = listOf("kayıp"), authorSubtitle = "Mimarlık"),
        Post("t4", User("team-ishtr", "ishtr"), "",
            "Profil düzenleme ekranları hazır. Adınızı, bölümünüzü ve biyografinizi değiştirmeyi deneyin ✨",
            Category.GENERAL, "2 sa.", likeCount = 19,
            tags = listOf("Yeddit"), authorSubtitle = "ACM431 · Yeddit ekibi"),
        Post("p3", User("u3", "Zeynep Kaya"), "",
            "Vize haftası için çalışma grubu kuruyoruz, istatistik dersi alan var mı?",
            Category.COURSES, "2 sa.", likeCount = 18,
            tags = listOf("VizeHaftası"), authorSubtitle = "Psikoloji"),
        Post("n6", User("c6", "Bilgi Güvenliği Kulübü"), "",
            "CTF gecesi için takım kayıtları açıldı! Başlangıç seviyesine özel ipuçları da olacak 🏴",
            Category.EVENTS, "3 sa.", likeCount = 51,
            tags = listOf("CTF", "siber"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_ctf),
        Post("p4", User("c2", "Müzik Kulübü"), "",
            "Akustik kampüs buluşması için sahne listesi doldu! Dinlemeye herkesi bekliyoruz 🎸",
            Category.EVENTS, "3 sa.", likeCount = 87,
            tags = listOf("müzik"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_concert),
        Post("n7", User("c5", "Girişimcilik Kulübü"), "",
            "Hackathon'a mentor olarak 5 girişimci geliyor. Fikrin varsa ekibini şimdiden kur 💡",
            Category.EVENTS, "4 sa.", likeCount = 39,
            tags = listOf("hackathon"), authorSubtitle = "Kulüp",
            demoImageRes = R.drawable.campus_event_hackathon),
        Post("n8", User("u5", "Mert Demir"), "",
            "Voleybol turnuvası için takımımıza 2 kişi arıyoruz, seviye önemli değil 🏐",
            Category.QUESTIONS, "5 sa.", likeCount = 22,
            tags = listOf("spor"), authorSubtitle = "Bilgisayar Müh.",
            demoImageRes = R.drawable.campus_event_volleyball),
        Post("n9", User("u3", "Zeynep Kaya"), "",
            "Yılbaşı pazarında el yapımı mum satacağım, standıma bekleriz 🕯️",
            Category.GENERAL, "6 sa.", likeCount = 48,
            tags = listOf("yılbaşı"), authorSubtitle = "Psikoloji",
            demoImageRes = R.drawable.campus_event_xmas),
        Post("n10", User("u1", "Ahmet Faruk Aydın"), "",
            "Satranç turnuvasına kim geliyor? Hazırlık için akşamları kütüphanede oynuyoruz ♟️",
            Category.QUESTIONS, "Dün", likeCount = 17,
            tags = listOf("satranç"), authorSubtitle = "İletişim Fak.",
            demoImageRes = R.drawable.campus_event_chess),
        Post("n11", User("u4", "Elif Yılmaz"), "",
            "Yurt dışında yüksek lisans düşünen var mı? Kariyer Merkezi'nin seminerine birlikte gidelim ✈️",
            Category.QUESTIONS, "Dün", likeCount = 29,
            tags = listOf("kariyer"), authorSubtitle = "Bilgisayar Müh.",
            demoImageRes = R.drawable.campus_event_masters),
    )

    private val likedBy = mutableMapOf<String, MutableSet<String>>()  // postId -> user ids
    private val savedBy = mutableMapOf<String, MutableSet<String>>()
    private val reportedBy = mutableMapOf<String, MutableSet<String>>()

    override fun getPosts(): List<Post> {
        val me = currentUserId()
        return posts.map { post ->
            val likes = likedBy[post.id].orEmpty()
            post.copy(
                likeCount = post.likeCount + likes.size,
                likedByMe = me in likes,
                savedByMe = me in savedBy[post.id].orEmpty(),
                reportedByMe = me in reportedBy[post.id].orEmpty()
            )
        }
    }
    override fun getLikers(postId: String): Set<String> = likedBy[postId].orEmpty().toSet()
    override fun addPost(post: Post) { posts.add(0, post.copy(likedByMe = false, savedByMe = false)) }
    // Only the author can delete a post
    override fun deletePost(postId: String) { posts.removeAll { it.id == postId && it.author.id == currentUserId() } }
    // One report per user, and never for the user's own post
    override fun reportPost(postId: String) {
        val me = currentUserId()
        if (posts.any { it.id == postId && it.author.id != me }) reportedBy.getOrPut(postId) { mutableSetOf() }.add(me)
    }
    override fun toggleSave(postId: String) { savedBy.toggle(postId, currentUserId()) }
    override fun toggleLike(postId: String) { likedBy.toggle(postId, currentUserId()) }
}

internal fun MutableMap<String, MutableSet<String>>.toggle(key: String, userId: String) {
    val users = getOrPut(key) { mutableSetOf() }
    if (!users.add(userId)) users.remove(userId)
}
