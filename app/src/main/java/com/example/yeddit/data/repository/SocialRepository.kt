package com.example.yeddit.data.repository

import androidx.annotation.DrawableRes
import androidx.compose.runtime.mutableIntStateOf
import com.example.yeddit.R
import com.example.yeddit.data.matchesSearch

// A person or club that has a profile page
data class UserProfile(
    val id: String,
    val name: String,
    val username: String,
    val department: String = "",
    val bio: String = "",
    @DrawableRes val cover: Int? = null,
    val isClub: Boolean = false,
    // Third line in search results: a person's club, or a club's field
    val tagline: String = ""
)

// Keeps who follows whom while the app is running.
// The logged-in account is resolved through currentUserId, so every account has its own follows.
class SocialRepository(
    private val currentUserId: () -> String,
    private val currentUserName: () -> String
) {
    // Compose reads this so screens update right after follow / unfollow
    val version = mutableIntStateOf(0)

    // People and texts from the Figma profile frames, clubs from the search frame
    private val profiles = listOf(
        UserProfile("u1", "Ahmet Faruk Aydın", "ahmetfarukaydin", "İletişim Fakültesi · 3. sınıf",
            "Kampüsten anlar, yeni fikirler ve iyi sohbetler. Burada paylaşacak çok şey var.", R.drawable.gallery_04_stars),
        UserProfile("u2", "Ece Şahin", "ecesahin", "Mimarlık Fakültesi · 1. sınıf",
            "Mimarlık, fotoğraf ve şehrin küçük detayları. Her köşede yeni bir kadraj.", R.drawable.gallery_11_venice, tagline = "Fotoğraf Kulübü"),
        UserProfile("u3", "Zeynep Kaya", "zeynepkaya", "Psikoloji · 2. sınıf",
            "Psikoloji, iyi filmler ve uzun sohbetler. Bir sonraki filmde görüşürüz!", R.drawable.gallery_09_film, tagline = "Sinema Kulübü"),
        UserProfile("u4", "Elif Yılmaz", "elifyilmaz", "Bilgisayar Mühendisliği · 3. sınıf",
            "Kod, kahve ve kampüste uzun yürüyüşler. Birlikte üretmeye her zaman varım. ☕", R.drawable.gallery_07_swirl),
        UserProfile("u5", "Mert Demir", "mertdemir", "Bilgisayar Mühendisliği",
            "Kod, kahve ve yeni projeler. Birlikte üretmek için her zaman buradayım.", R.drawable.gallery_10_football, tagline = "Yazılım Kulübü"),
        UserProfile("c1", "Fotoğraf Kulübü", "fotografkulubu", "Kulüp",
            "Kampüsü birlikte keşfet", R.drawable.campus_event_walk, isClub = true, tagline = "Sanat ve yaratıcılık"),
        UserProfile("c2", "Müzik Kulübü", "muzikkulubu", "Kulüp",
            "Kampüsün ritmine katıl", R.drawable.campus_event_concert, isClub = true, tagline = "Müzik ve sahne"),
        UserProfile("c3", "Sinema Kulübü", "sinemakulubu", "Kulüp",
            "Her film, yeni bir bakış açısı", R.drawable.campus_event_film, isClub = true, tagline = "Sinema ve kültür"),
        UserProfile("c4", "Yazılım Kulübü", "yazilimkulubu", "Kulüp",
            "Birlikte üret, birlikte öğren", R.drawable.campus_event_compose, isClub = true, tagline = "Teknoloji ve yazılım"),
        UserProfile("c5", "Girişimcilik Kulübü", "girisimcilikkulubu", "Kulüp",
            "Fikrini birlikte büyüt", R.drawable.campus_event_hackathon, isClub = true, tagline = "İnovasyon ve girişimcilik"),
        UserProfile("c6", "Bilgi Güvenliği Kulübü", "bilgiguvenligi", "Kulüp",
            "", R.drawable.campus_event_ctf, isClub = true, tagline = "Teknoloji ve yazılım"),
        UserProfile("c7", "Yeddit Team", "yedditteam", "Kulüp",
            "ACM431 mobil uygulama projesi ekibi", R.drawable.gallery_03_lawn, isClub = true, tagline = "Proje ekibi"),
        UserProfile("team-peker", "Peker Tulumcu", "pekertulumcu", "ACM431 · Yeddit ekibi", "", R.drawable.campus_event_acm1, tagline = "Yeddit Team"),
        UserProfile("team-fatih", "Fatih Tunç", "fatihtunc", "ACM431 · Yeddit ekibi", "", R.drawable.campus_event_acm2, tagline = "Yeddit Team"),
        UserProfile("team-mo", "Mo Mansour", "momansour", "ACM431 · Yeddit ekibi", "", R.drawable.campus_event_trophy, tagline = "Yeddit Team"),
        UserProfile("team-ishtr", "ishtr", "ishtr", "ACM431 · Yeddit ekibi", "", R.drawable.gallery_01_faculty, tagline = "Yeddit Team")
    ).associateBy { it.id }

    // Accounts that logged in on this phone, so they can be opened from their posts too
    private val accounts = mutableMapOf<String, UserProfile>()

    // follower id -> ids they follow
    private val follows = mutableMapOf(
        "u1" to mutableSetOf("u2", "u3", "c1", "c3", "team-peker"),
        "u2" to mutableSetOf("u1", "u3", "u4", "c1", "c3"),
        "u3" to mutableSetOf("u1", "u2", "u4", "c2", "c3"),
        "u4" to mutableSetOf("u2", "u3", "u5", "c4", "c6"),
        "u5" to mutableSetOf("u1", "u4", "c4", "c5", "c6"),
        "team-peker" to mutableSetOf("team-fatih", "team-mo", "team-ishtr", "u1", "c6", "c4", "c7"),
        "team-fatih" to mutableSetOf("team-peker", "team-mo", "team-ishtr", "c4", "c5", "c7"),
        "team-mo" to mutableSetOf("team-peker", "team-fatih", "team-ishtr", "c4", "c2", "c7"),
        "team-ishtr" to mutableSetOf("team-peker", "team-fatih", "team-mo", "c1", "c2", "c7")
    )
    private val startedAccounts = mutableSetOf<String>()

    // A new account starts like the Figma profile: Mert and Zeynep follow it,
    // it follows Zeynep and Ece, plus two clubs
    private fun me(): String {
        val id = currentUserId()
        if (startedAccounts.add(id)) {
            follows.getOrPut(id) { mutableSetOf() }.addAll(listOf("u3", "u2", "c1", "c2"))
            follows.getValue("u5").add(id)
            follows.getValue("u3").add(id)
        }
        if (id !in accounts) accounts[id] = UserProfile(id, currentUserName(), "")
        return id
    }

    // Called with the saved profile, so other accounts see the current name and biography
    fun updateAccount(profile: UserProfile) {
        if (accounts[profile.id] == profile) return
        accounts[profile.id] = profile
        version.intValue++
    }

    // Current name of an account that logged in on this phone
    fun accountName(id: String): String? = accounts[id]?.name?.ifBlank { null }

    fun profile(id: String): UserProfile {
        me()
        return profiles[id] ?: accounts[id] ?: UserProfile(id, id, id)
    }

    fun profileByName(name: String): UserProfile? = profiles.values.firstOrNull { it.name == name }

    // Search by name, username, department or club. Accounts of this phone are found too.
    fun searchPeople(query: String): List<UserProfile> {
        val myId = me()
        return (profiles.values.filterNot { it.isClub } + accounts.values.filter { it.id != myId })
            .filter { matchesSearch(query, it.name, it.username, it.department, it.tagline) }
    }

    fun searchClubs(query: String): List<UserProfile> = profiles.values.filter { it.isClub }
        .filter { matchesSearch(query, it.name, it.username, it.bio, it.tagline) }

    fun isFollowing(id: String): Boolean = id in follows[me()].orEmpty()
    fun followsMe(id: String): Boolean = me() in follows[id].orEmpty()

    fun followersOf(id: String): List<UserProfile> {
        me()
        return follows.filterValues { id in it }.keys.map { profile(it) }
    }

    fun followingOf(id: String): List<UserProfile> {
        me()
        return follows[id].orEmpty().map { profile(it) }
    }

    fun toggleFollow(id: String) {
        val myId = me()
        if (id == myId) return
        val mine = follows.getOrPut(myId) { mutableSetOf() }
        if (!mine.add(id)) mine.remove(id)
        version.intValue++
    }
}
