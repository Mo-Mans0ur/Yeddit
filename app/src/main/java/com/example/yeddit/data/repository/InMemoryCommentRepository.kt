package com.example.yeddit.data.repository
import com.example.yeddit.data.model.*
import java.util.UUID
// Bookmarks are kept per user, so every account sees only its own.
class InMemoryCommentRepository(
    private val currentUserId: () -> String = { "me" }
) : CommentRepository {
    private val savedBy = mutableMapOf<String, MutableSet<String>>()  // commentId -> user ids
    private val comments = mutableListOf(
        Comment("tc0", "t1", User("team-peker", "Peker Tulumcu"), "Engin hocamıza selamlar 👋 Bunu okuyorsanız hocam, uygulama çalışıyor 😄", "Şimdi"),
        Comment("tc1", "t1", User("team-fatih", "Fatih Tunç"), "Takvim çok iyi olmuş 🔥", "8 dk."),
        Comment("tc2", "t1", User("team-mo", "Mo Mansour"), "Looks great, see you on Jan 4!", "6 dk."),
        Comment("tc3", "t1", User("team-ishtr", "ishtr"), "Sunum provasını ne zaman yapıyoruz?", "3 dk."),
        Comment("n1c1", "n1", User("u2", "Ece Şahin"), "Sıraya girdim, yer tutarım 😂", "15 dk."),
        Comment("n1c2", "n1", User("team-fatih", "Fatih Tunç"), "Mantı günü kaçmaz", "12 dk."),
        Comment("n1c3", "n1", User("u3", "Zeynep Kaya"), "Yoğurtlu mu sarımsaklı mı, kritik soru", "10 dk."),
        Comment("tc9", "p1", User("team-peker", "Peker Tulumcu"), "Ben 3. katı öneririm, priz bol 🔌", "15 dk."),
        Comment("c1", "p1", User("u2", "Ece Şahin"), "Ben genelde ikinci katta çalışıyorum.", "10 dk."),
        Comment("c2", "p1", User("u3", "Zeynep Kaya"), "Priz olan masalar sabah daha boş oluyor.", "5 dk."),
        Comment("n2c1", "n2", User("u5", "Mert Demir"), "Hangi film oynuyor?", "30 dk."),
        Comment("n2c2", "n2", User("c3", "Sinema Kulübü"), "Sürpriz! Bilim kurgu olduğunu söyleyebiliriz 🚀", "25 dk."),
        Comment("tc4", "t2", User("team-peker", "Peker Tulumcu"), "Arama çok hızlı olmuş, eline sağlık", "25 dk."),
        Comment("t2c2", "t2", User("u4", "Elif Yılmaz"), "Gönderi paylaştım, sorunsuz çalıştı 👍", "20 dk."),
        Comment("n3c1", "n3", User("u1", "Ahmet Faruk Aydın"), "Ben isterim, çok iyi olur 🙏", "45 dk."),
        Comment("n3c2", "n3", User("u5", "Mert Demir"), "Bana da lütfen!", "40 dk."),
        Comment("n3c3", "n3", User("team-peker", "Peker Tulumcu"), "Özdeğer kısmı varsa altın değerinde", "35 dk."),
        Comment("tc5", "t3", User("team-peker", "Peker Tulumcu"), "Yeddit kazanır bence 🏆", "45 dk."),
        Comment("tc6", "t3", User("team-ishtr", "ishtr"), "Count me in!", "30 dk."),
        Comment("c3", "p2", User("u1", "Ahmet Faruk Aydın"), "Çok güzel bir fotoğraf!", "30 dk."),
        Comment("n4c1", "n4", User("team-fatih", "Fatih Tunç"), "Ben geliyorum, Compose'u burada öğrendim zaten 😄", "50 dk."),
        Comment("n5c1", "n5", User("u5", "Mert Demir"), "Güvenliğe sor, kayıp eşyalar orada toplanıyor", "1 sa."),
        Comment("n5c2", "n5", User("u2", "Ece Şahin"), "Buldum! Teşekkürler 🙌", "40 dk."),
        Comment("tc7", "t4", User("team-mo", "Mo Mansour"), "The profile page looks clean 👌", "1 sa."),
        Comment("tc8", "t4", User("team-fatih", "Fatih Tunç"), "Profil fotoğrafı yükleme de gelecek mi?", "50 dk."),
        Comment("n6c1", "n6", User("team-peker", "Peker Tulumcu"), "Bizim takım hazır 🏴‍☠️", "2 sa."),
        Comment("n6c2", "n6", User("u1", "Ahmet Faruk Aydın"), "Hiç bilmeyen de gelebilir mi?", "2 sa."),
        Comment("n6c3", "n6", User("c6", "Bilgi Güvenliği Kulübü"), "Tabii, başlangıç soruları var 🙂", "1 sa."),
        Comment("n7c1", "n7", User("team-mo", "Mo Mansour"), "We'll be there with the Yeddit team!", "3 sa."),
        Comment("n8c1", "n8", User("u2", "Ece Şahin"), "Ben varım, smaçta iyi sayılırım 🏐", "4 sa."),
        Comment("n9c1", "n9", User("u4", "Elif Yılmaz"), "Kesin geliyorum, vanilyalı varsa ayırır mısın? 🕯️", "5 sa."),
        Comment("n10c1", "n10", User("u5", "Mert Demir"), "Geçen sene finalde kaybettim, rövanş zamanı ♟️", "Dün"),
        Comment("n11c1", "n11", User("u2", "Ece Şahin"), "Ben de geliyorum, Almanya'yı düşünüyorum", "Dün"),
    )
    override fun getComments(postId: String): List<Comment> {
        val me = currentUserId()
        return comments.filter { it.postId == postId }
            .map { it.copy(savedByMe = me in savedBy[it.id].orEmpty()) }
    }
    override fun addComment(postId: String, author: User, content: String, imageUri: String?) {
        if (content.isNotBlank() || imageUri != null) comments.add(
            Comment(UUID.randomUUID().toString(), postId, author, content.trim(), "Şimdi", imageUri = imageUri)
        )
    }
    override fun toggleSave(commentId: String) { savedBy.toggle(commentId, currentUserId()) }
}
