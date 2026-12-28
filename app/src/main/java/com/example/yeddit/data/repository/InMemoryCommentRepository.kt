package com.example.yeddit.data.repository
import com.example.yeddit.data.model.*
import java.util.UUID
// Likes and bookmarks are kept per user, so every account sees only its own.
class InMemoryCommentRepository(
    private val currentUserId: () -> String = { "me" }
) : CommentRepository {
    private val savedBy = mutableMapOf<String, MutableSet<String>>()  // commentId -> user ids
    private val likedBy = mutableMapOf<String, MutableSet<String>>()
    private val comments = mutableListOf(
        Comment("e1", "t0", User("team-fatih", "Fatih Tunç"), "Emeğiniz için teşekkürler hocam 🙏", "4 dk.", likeCount = 24),
        Comment("e2", "t0", User("team-mo", "Mo Mansour"), "Thank you for this semester!", "3 dk.", likeCount = 19),
        Comment("e3", "t0", User("team-ishtr", "ishtr"), "Teşekkürler hocam, çok şey öğrendik", "2 dk.", likeCount = 17),
        Comment("tc3r", "t1", User("team-peker", "Peker Tulumcu"), "Cumartesi 14.00 uygun mu? Kütüphanede buluşalım", "2 dk.", likeCount = 3, parentId = "tc3"),
        Comment("n1c3r", "n1", User("u5", "Mert Demir"), "Sarımsaksız mantı olmaz 😄", "8 dk.", likeCount = 15, parentId = "n1c3"),
        Comment("c1r", "p1", User("u1", "Ahmet Faruk Aydın"), "İkinci kat akşamları kalabalık oluyor ama", "6 dk.", likeCount = 2, parentId = "c1"),
        Comment("tc8r", "t4", User("team-ishtr", "ishtr"), "Geldi bile, profil düzenlemeden seçebiliyorsun 🎉", "20 dk.", likeCount = 9, parentId = "tc8"),
        Comment("y1", "y1", User("u2", "Ece Şahin"), "Takvim çok kullanışlı, elinize sağlık", "25 dk.", likeCount = 7),
        Comment("tc0", "t1", User("team-peker", "Peker Tulumcu"), "Engin hocamıza selamlar 👋 Bunu okuyorsanız hocam, uygulama çalışıyor 😄", "Şimdi", likeCount = 38),
        Comment("tc1", "t1", User("team-fatih", "Fatih Tunç"), "Takvim çok iyi olmuş 🔥", "8 dk.", likeCount = 12),
        Comment("tc2", "t1", User("team-mo", "Mo Mansour"), "Looks great, see you on Jan 4!", "6 dk.", likeCount = 9),
        Comment("tc3", "t1", User("team-ishtr", "ishtr"), "Sunum provasını ne zaman yapıyoruz?", "3 dk.", likeCount = 4),
        Comment("n1c1", "n1", User("u2", "Ece Şahin"), "Sıraya girdim, yer tutarım 😂", "15 dk.", likeCount = 16),
        Comment("n1c2", "n1", User("team-fatih", "Fatih Tunç"), "Mantı günü kaçmaz", "12 dk.", likeCount = 7),
        Comment("n1c3", "n1", User("u3", "Zeynep Kaya"), "Yoğurtlu mu sarımsaklı mı, kritik soru", "10 dk.", likeCount = 21),
        Comment("tc9", "p1", User("team-peker", "Peker Tulumcu"), "Ben 3. katı öneririm, priz bol 🔌", "15 dk.", likeCount = 11),
        Comment("c1", "p1", User("u2", "Ece Şahin"), "Ben genelde ikinci katta çalışıyorum.", "10 dk.", likeCount = 5),
        Comment("c2", "p1", User("u3", "Zeynep Kaya"), "Priz olan masalar sabah daha boş oluyor.", "5 dk.", likeCount = 8),
        Comment("n2c1", "n2", User("u5", "Mert Demir"), "Hangi film oynuyor?", "30 dk.", likeCount = 3),
        Comment("n2c2", "n2", User("c3", "Sinema Kulübü"), "Sürpriz! Bilim kurgu olduğunu söyleyebiliriz 🚀", "25 dk.", likeCount = 14, parentId = "n2c1"),
        Comment("tc4", "t2", User("team-peker", "Peker Tulumcu"), "Arama çok hızlı olmuş, eline sağlık", "25 dk.", likeCount = 10),
        Comment("t2c2", "t2", User("u4", "Elif Yılmaz"), "Gönderi paylaştım, sorunsuz çalıştı 👍", "20 dk.", likeCount = 6),
        Comment("n3c1", "n3", User("u1", "Ahmet Faruk Aydın"), "Ben isterim, çok iyi olur 🙏", "45 dk.", likeCount = 9),
        Comment("n3c2", "n3", User("u5", "Mert Demir"), "Bana da lütfen!", "40 dk.", likeCount = 4),
        Comment("n3c3", "n3", User("team-peker", "Peker Tulumcu"), "Özdeğer kısmı varsa altın değerinde", "35 dk.", likeCount = 7),
        Comment("tc5", "t3", User("team-peker", "Peker Tulumcu"), "Yeddit kazanır bence 🏆", "45 dk.", likeCount = 19),
        Comment("tc6", "t3", User("team-ishtr", "ishtr"), "Count me in!", "30 dk.", likeCount = 8),
        Comment("c3", "p2", User("u1", "Ahmet Faruk Aydın"), "Çok güzel bir fotoğraf!", "30 dk.", likeCount = 5),
        Comment("n4c1", "n4", User("team-fatih", "Fatih Tunç"), "Ben geliyorum, Compose'u burada öğrendim zaten 😄", "50 dk.", likeCount = 12),
        Comment("n5c1", "n5", User("u5", "Mert Demir"), "Güvenliğe sor, kayıp eşyalar orada toplanıyor", "1 sa.", likeCount = 6),
        Comment("n5c2", "n5", User("u2", "Ece Şahin"), "Buldum! Teşekkürler 🙌", "40 dk.", likeCount = 22, parentId = "n5c1"),
        Comment("tc7", "t4", User("team-mo", "Mo Mansour"), "The profile page looks clean 👌", "1 sa.", likeCount = 7),
        Comment("tc8", "t4", User("team-fatih", "Fatih Tunç"), "Profil fotoğrafı yükleme de gelecek mi?", "50 dk.", likeCount = 5),
        Comment("n6c1", "n6", User("team-peker", "Peker Tulumcu"), "Bizim takım hazır 🏴‍☠️", "2 sa.", likeCount = 13),
        Comment("n6c2", "n6", User("u1", "Ahmet Faruk Aydın"), "Hiç bilmeyen de gelebilir mi?", "2 sa.", likeCount = 3),
        Comment("n6c3", "n6", User("c6", "Bilgi Güvenliği Kulübü"), "Tabii, başlangıç soruları var 🙂", "1 sa.", likeCount = 9, parentId = "n6c2"),
        Comment("n7c1", "n7", User("team-mo", "Mo Mansour"), "We'll be there with the Yeddit team!", "3 sa.", likeCount = 11),
        Comment("n8c1", "n8", User("u2", "Ece Şahin"), "Ben varım, smaçta iyi sayılırım 🏐", "4 sa.", likeCount = 6),
        Comment("n9c1", "n9", User("u4", "Elif Yılmaz"), "Kesin geliyorum, vanilyalı varsa ayırır mısın? 🕯️", "5 sa.", likeCount = 8),
        Comment("n10c1", "n10", User("u5", "Mert Demir"), "Geçen sene finalde kaybettim, rövanş zamanı ♟️", "Dün", likeCount = 10),
        Comment("n11c1", "n11", User("u2", "Ece Şahin"), "Ben de geliyorum, Almanya'yı düşünüyorum", "Dün", likeCount = 4),
    )
    override fun getComments(postId: String): List<Comment> {
        val me = currentUserId()
        return comments.filter { it.postId == postId }
            .map {
                val likes = likedBy[it.id].orEmpty()
                it.copy(savedByMe = me in savedBy[it.id].orEmpty(), likedByMe = me in likes, likeCount = it.likeCount + likes.size)
            }
    }
    override fun addComment(postId: String, author: User, content: String, imageUri: String?, parentId: String?) {
        if (content.isNotBlank() || imageUri != null) comments.add(
            Comment(UUID.randomUUID().toString(), postId, author, content.trim(), "Şimdi", imageUri = imageUri, parentId = parentId)
        )
    }
    override fun toggleSave(commentId: String) { savedBy.toggle(commentId, currentUserId()) }
    override fun toggleLike(commentId: String) { likedBy.toggle(commentId, currentUserId()) }
    // Only the author can delete a comment; its replies go with it
    override fun deleteComment(commentId: String) {
        if (comments.none { it.id == commentId && it.author.id == currentUserId() }) return
        comments.removeAll { it.id == commentId || it.parentId == commentId }
    }
}
