package com.example.yeddit.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
fun currentAppLanguage(): AuthLanguage {
    val context = LocalContext.current

    val storage = remember(context) { AuthLanguageStorage(context) }
    val language =
        remember(storage) { androidx.compose.runtime.mutableStateOf(storage.loadLanguage()) }
    androidx.compose.runtime.DisposableEffect(storage) {
        val unsubscribe = storage.observeLanguage { language.value = it }; language.value =
        storage.loadLanguage(); onDispose { unsubscribe() }
    }
    return language.value
}

@Composable
fun appText(
    english: String,
    turkish: String
): String {
    return if (currentAppLanguage() == AuthLanguage.EN) {
        english
    } else {
        turkish
    }
}

// Locale for dates and month names in the selected app language
@Composable
fun appLocale(): java.util.Locale =
    if (currentAppLanguage() == AuthLanguage.EN) java.util.Locale.ENGLISH
    else java.util.Locale.forLanguageTag("tr-TR")

// Short labels that come with the sample data (times, departments, club texts).
// Posts and comments themselves stay in the language they were written in.
private val sampleLabels = mapOf(
    "Şimdi" to "Now", "Dün" to "Yesterday", "Kulüp" to "Club",
    "Kişisel hesabım" to "Personal account",
    "İletişim Fak." to "Communication", "Psikoloji" to "Psychology", "Mimarlık" to "Architecture",
    "Bilgisayar Müh." to "Computer Eng.", "Bilgisayar Mühendisliği" to "Computer Engineering",
    "ACM431 · Yeddit ekibi" to "ACM431 · Yeddit team",
    "Bilgi Güvenliği Teknolojileri" to "Information Security Technologies",
    "İletişim Fakültesi · 3. sınıf" to "Faculty of Communication · 3rd year",
    "Mimarlık Fakültesi · 1. sınıf" to "Faculty of Architecture · 1st year",
    "Psikoloji · 2. sınıf" to "Psychology · 2nd year",
    "Bilgisayar Mühendisliği · 3. sınıf" to "Computer Engineering · 3rd year",
    "Kampüsü birlikte keşfet" to "Discover the campus together",
    "Birlikte üret, birlikte öğren" to "Build together, learn together",
    "Her film, yeni bir bakış açısı" to "Every film, a new point of view",
    "Kampüsün ritmine katıl" to "Join the rhythm of the campus",
    "Fikrini birlikte büyüt" to "Grow your idea together",
    "Sanat ve yaratıcılık" to "Art and creativity", "Teknoloji ve yazılım" to "Technology and software",
    "Sinema ve kültür" to "Cinema and culture", "Müzik ve sahne" to "Music and stage",
    "İnovasyon ve girişimcilik" to "Innovation and entrepreneurship",
    "Kampüsten anlar, yeni fikirler ve iyi sohbetler. Burada paylaşacak çok şey var." to
        "Moments from campus, new ideas and good conversations. There is a lot to share here.",
    "Mimarlık, fotoğraf ve şehrin küçük detayları. Her köşede yeni bir kadraj." to
        "Architecture, photography and the small details of the city. A new frame on every corner.",
    "Psikoloji, iyi filmler ve uzun sohbetler. Bir sonraki filmde görüşürüz!" to
        "Psychology, good films and long conversations. See you at the next film!",
    "Kod, kahve ve kampüste uzun yürüyüşler. Birlikte üretmeye her zaman varım. ☕" to
        "Code, coffee and long walks on campus. Always up for building something together. ☕",
    "Kod, kahve ve yeni projeler. Birlikte üretmek için her zaman buradayım." to
        "Code, coffee and new projects. Always here to build together.",
    "ACM431 mobil uygulama projesi ekibi" to "ACM431 mobile app project team", "Proje ekibi" to "Project team",
    "Fotoğraf Kulübü" to "Photography Club", "Yazılım Kulübü" to "Software Club",
    "Sinema Kulübü" to "Cinema Club", "Müzik Kulübü" to "Music Club",
    "Girişimcilik Kulübü" to "Entrepreneurship Club", "Bilgi Güvenliği Kulübü" to "Information Security Club"
)

@Composable
fun sampleText(text: String): String {
    if (currentAppLanguage() != AuthLanguage.EN) return text
    sampleLabels[text]?.let { return it }
    return when {
        text.endsWith(" dk.") -> text.removeSuffix(" dk.") + " min"
        text.endsWith(" sa.") -> text.removeSuffix(" sa.") + " h"
        else -> text
    }
}
