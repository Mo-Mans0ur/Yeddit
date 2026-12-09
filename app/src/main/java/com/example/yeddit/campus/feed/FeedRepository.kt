package com.example.yeddit.campus.feed

import com.example.yeddit.R
import kotlinx.coroutines.delay

interface FeedRepository {
    suspend fun getFeed(): Feed
    suspend fun setLiked(postId: String, liked: Boolean): FeedPost
    suspend fun setSaved(postId: String, saved: Boolean): FeedPost
    suspend fun addComment(postId: String, text: String): FeedPost
    suspend fun setCommentSaved(postId: String, commentId: String, saved: Boolean): FeedPost
}

// In-memory sample feed. Texts, people and photos follow the Figma "forum" frame.
class DemoFeedRepository(
    private val networkDelayMs: Long = 300
) : FeedRepository {

    private val me = FeedAuthor("Elif Yılmaz", "Kişisel hesabın", R.drawable.campus_avatar_user)
    private val ahmet = FeedAuthor("Ahmet Faruk Aydın", "İletişim Fak.", R.drawable.campus_avatar_ahmet)
    private val zeynep = FeedAuthor("Zeynep Kaya", "İletişim Fak.", R.drawable.campus_avatar_zeynep)
    private val photoClub = FeedAuthor("Fotoğraf Kulübü", "Kulüp", clubIcon = R.drawable.campus_ic_camera)
    private val musicClub = FeedAuthor("Müzik Kulübü", "Kulüp", clubIcon = R.drawable.campus_ic_music)
    private val securityClub = FeedAuthor("Bilgi Güvenliği Kulübü", "Kulüp", clubIcon = R.drawable.campus_ic_users)

    private var commentSeq = 100

    private val posts = mutableListOf(
        FeedPost(
            id = "p1",
            author = ahmet,
            timeLabel = "24 dk.",
            text = "Kütüphanede sessiz çalışmak için en sevdiğiniz kat hangisi? 📚",
            likeCount = 32,
            isSaved = true,
            comments = listOf(
                FeedComment("c1", zeynep, "Kesinlikle 3. kat, cam kenarı 🙌", "20 dk.", isSaved = true),
                FeedComment("c2", me, "2. kattaki bireysel masalar çok iyi.", "12 dk.")
            ),
            commentCount = 14
        ),
        FeedPost(
            id = "p2",
            author = photoClub,
            timeLabel = "1 sa.",
            text = "Sonbahar yürüyüşünden ilk kareler. Cumartesi yine buradayız!",
            image = R.drawable.campus_post_building,
            likeCount = 32,
            comments = listOf(
                FeedComment("c3", ahmet, "Bu bina hangi fakülte?", "45 dk."),
                FeedComment("c4", photoClub, "Güzel Sanatlar binası, arka cephe 📸", "40 dk.")
            ),
            commentCount = 14
        ),
        FeedPost(
            id = "p3",
            author = zeynep,
            timeLabel = "24 dk",
            text = "Vize haftası için çalışma grubu kuruyoruz, istatistik dersi alan var mı?",
            likeCount = 18,
            comments = listOf(FeedComment("c5", ahmet, "Ben varım, DM attım.", "10 dk.")),
            commentCount = 6
        ),
        FeedPost(
            id = "p4",
            author = musicClub,
            timeLabel = "3 sa.",
            text = "Akustik kampüs buluşması için sahne listesi doldu! Dinlemeye herkesi bekliyoruz 🎸",
            image = R.drawable.campus_event_concert,
            likeCount = 87,
            commentCount = 23
        ),
        FeedPost(
            id = "p5",
            author = securityClub,
            timeLabel = "5 sa.",
            text = "CTF gecesi kayıtları açıldı. Takımın yoksa etkinlikte takım bulabilirsin.",
            likeCount = 41,
            commentCount = 9
        )
    )

    override suspend fun getFeed(): Feed {
        delay(networkDelayMs)
        return Feed(
            announcement = FeedAnnouncement(
                title = "Fotoğraf Klubü Yeni Bir Etkinlik Yükledi",
                body = "Sende aramıza katıl!"
            ),
            posts = posts.toList()
        )
    }

    override suspend fun setLiked(postId: String, liked: Boolean): FeedPost = update(postId) {
        if (it.isLiked == liked) it
        else it.copy(isLiked = liked, likeCount = it.likeCount + if (liked) 1 else -1)
    }

    override suspend fun setSaved(postId: String, saved: Boolean): FeedPost =
        update(postId) { it.copy(isSaved = saved) }

    override suspend fun addComment(postId: String, text: String): FeedPost = update(postId) {
        val comment = FeedComment("c${commentSeq++}", me, text.trim(), "şimdi")
        it.copy(comments = it.comments + comment, commentCount = it.commentCount + 1)
    }

    override suspend fun setCommentSaved(postId: String, commentId: String, saved: Boolean): FeedPost =
        update(postId) { post ->
            post.copy(comments = post.comments.map { if (it.id == commentId) it.copy(isSaved = saved) else it })
        }

    private suspend fun update(postId: String, transform: (FeedPost) -> FeedPost): FeedPost {
        delay(networkDelayMs / 3)
        val index = posts.indexOfFirst { it.id == postId }
        require(index >= 0) { "Gönderi bulunamadı" }
        return transform(posts[index]).also { posts[index] = it }
    }
}
