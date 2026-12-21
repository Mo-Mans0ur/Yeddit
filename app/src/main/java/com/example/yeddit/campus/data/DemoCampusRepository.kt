package com.example.yeddit.campus.data

import com.example.yeddit.R
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

// In-memory sample data. Dates are relative to today so the demo always
// shows upcoming events. Phone numbers are placeholders, not real numbers.
class DemoCampusRepository(
    private val today: LocalDate = LocalDate.now(),
    private val networkDelayMs: Long = 400,
    // Joined / saved events are kept per user, so every account sees only its own
    private val currentUserId: () -> String = { "me" }
) : CampusRepository {

    private val joinedBy = mutableMapOf<String, MutableSet<String>>()  // eventId -> user ids
    private val savedBy = mutableMapOf<String, MutableSet<String>>()


    // ACM431 presentations are always on 4-5 January (the next one coming up)
    private val acmDay: LocalDate = LocalDate.of(today.year, 1, 4).let {
        if (today.isAfter(it.plusDays(1))) it.plusYears(1) else it
    }

    private val events = mutableListOf(
        CampusEvent(
            id = "e1",
            title = "Kampüste fotoğraf yürüyüşü",
            description = "Kampüsün sonbahar ışığını birlikte keşfedelim. " +
                "Telefonunu ya da fotoğraf makineni al, gel.",
            organizer = "Fotoğraf Kulübü",
            category = EventCategory.STUDENT,
            date = today.plusDays(2),
            startTime = LocalTime.of(17, 30),
            endTime = LocalTime.of(19, 0),
            location = "Güzel Sanatlar önü",
            attendeeCount = 32,
            capacity = 40,
            coverImage = R.drawable.campus_event_walk,
            coverColors = 0xFF8C4A2F to 0xFFE0A458
        ),
        CampusEvent(
            id = "e2",
            title = "Akustik kampüs buluşması",
            description = "Açık mikrofon gecesi: enstrümanını getir, sahneye çık " +
                "ya da sadece dinle. Sıcak içecekler kulüpten.",
            organizer = "Müzik Kulübü",
            category = EventCategory.MUSIC,
            date = today.plusDays(5),
            startTime = LocalTime.of(20, 0),
            endTime = LocalTime.of(22, 30),
            location = "Sosyal Tesisler · Etkinlik salonu",
            attendeeCount = 118,
            coverImage = R.drawable.campus_event_concert,
                        coverColors = 0xFF2B1B4F to 0xFFC2477A
        ),
        CampusEvent(
            id = "e3",
            title = "CTF gecesi",
            description = "Takımını kur ya da orada takım bul. Web, kripto ve " +
                "forensics soruları; başlangıç seviyesine uygun ipuçları var.",
            organizer = "Bilgi Güvenliği Kulübü",
            category = EventCategory.CLUB,
            date = today.plusDays(6),
            startTime = LocalTime.of(18, 0),
            endTime = LocalTime.of(23, 59),
            location = "Mühendislik Fakültesi · Lab 3",
            attendeeCount = 54,
            capacity = 60,
            coverImage = R.drawable.campus_event_ctf,
            coverColors = 0xFF0F2E2A to 0xFF3FA37C
        ),
        CampusEvent(
            id = "e4",
            title = "Yurt dışında yüksek lisans semineri",
            description = "Başvuru takvimi, burslar ve niyet mektubu üzerine " +
                "mezunlarla soru-cevap.",
            organizer = "Kariyer Merkezi",
            category = EventCategory.CAREER,
            date = today.plusDays(8),
            startTime = LocalTime.of(13, 0),
            endTime = LocalTime.of(14, 30),
            location = "Rektörlük · Konferans salonu",
            attendeeCount = 76,
            coverImage = R.drawable.campus_event_masters,
            coverColors = 0xFF1F3A5F to 0xFF7FA7D9
        ),
        CampusEvent(
            id = "e5",
            title = "Voleybol turnuvası",
            description = "Takım kayıtları etkinlik günü saat 10:00'a kadar açık. " +
                "Seyirciler de davetli!",
            organizer = "Spor Kulübü",
            category = EventCategory.SPORTS,
            date = today.plusDays(10),
            startTime = LocalTime.of(10, 30),
            endTime = LocalTime.of(17, 0),
            location = "Spor Salonu",
            attendeeCount = 140,
            priceTl = 50,
            coverImage = R.drawable.campus_event_volleyball,
            coverColors = 0xFF6B1F2B to 0xFFE07A5F
        ),
        CampusEvent(
            id = "e6",
            title = "Yapay zekâ ve etik paneli",
            description = "Akademisyenler ve sektörden konuklarla yapay zekânın " +
                "eğitim ve iş hayatındaki etkileri.",
            organizer = "Felsefe Bölümü",
            category = EventCategory.ACADEMIC,
            date = today.plusDays(12),
            startTime = LocalTime.of(15, 0),
            endTime = LocalTime.of(17, 0),
            location = "Kütüphane · Seminer odası",
            attendeeCount = 41,
            capacity = 80,
            coverImage = R.drawable.campus_event_ai,
            coverColors = 0xFF3D3B3C to 0xFFA39A9E
        )
    )


    init {
        events += listOf(
            CampusEvent(
                id = "e7",
                title = "Kart oyunları turnuvası",
                description = "UNO, Catan ve Monopoly Deal masaları kuruluyor. " +
                    "Tek başına gel, masada takım bul. Kazanana kulüp hediyesi var.",
                organizer = "Kutu Oyunları Kulübü",
                category = EventCategory.CLUB,
                date = today.plusDays(3),
                startTime = LocalTime.of(18, 30),
                endTime = LocalTime.of(22, 0),
                location = "Öğrenci Merkezi · Oyun odası",
                attendeeCount = 46,
                capacity = 64,
                coverImage = R.drawable.campus_event_cards,
                coverColors = 0xFF3B2A5C to 0xFFE29587
            ),
            CampusEvent(
                id = "e8",
                title = "Kampüs doğa yürüyüşü",
                description = "Kampüsün arkasındaki koru yolunda 5 km'lik kolay bir yürüyüş. " +
                    "Rahat ayakkabı ve su getirmeyi unutma.",
                organizer = "Doğa Sporları Kulübü",
                category = EventCategory.SPORTS,
                date = today.plusDays(16),
                startTime = LocalTime.of(9, 30),
                endTime = LocalTime.of(12, 30),
                location = "Ana kapı önü (buluşma)",
                attendeeCount = 58,
                coverImage = R.drawable.campus_event_walk,
                coverColors = 0xFF2F5D3A to 0xFF9BC48A
            ),
            CampusEvent(
                id = "e9",
                title = "Yılbaşı kampüs pazarı",
                description = "Öğrencilerin el yapımı ürünleri, ikinci el kitaplar ve sıcak çikolata.",
                organizer = "Öğrenci Konseyi",
                category = EventCategory.STUDENT,
                date = today.plusDays(4),
                startTime = LocalTime.of(12, 0),
                endTime = LocalTime.of(18, 0),
                location = "Merkez çim alan",
                attendeeCount = 210,
                coverImage = R.drawable.campus_event_xmas,
                coverColors = 0xFF6B1F2B to 0xFFE6B655
            ),
            CampusEvent(
                id = "e10",
                title = "Kampüs sineması: film gecesi",
                description = "Dev perdede kült bir bilim kurgu filmi. Patlamış mısır kulüpten, " +
                    "battaniyeni getirmeyi unutma.",
                organizer = "Sinema Kulübü",
                category = EventCategory.CLUB,
                date = today.plusDays(1),
                startTime = LocalTime.of(19, 30),
                endTime = LocalTime.of(22, 0),
                location = "Kültür Merkezi · Salon B",
                attendeeCount = 88,
                capacity = 120,
                coverImage = R.drawable.campus_event_film,
                coverColors = 0xFF0B0E18 to 0xFF2B3766
            ),
            CampusEvent(
                id = "e11",
                title = "Jetpack Compose atölyesi",
                description = "Sıfırdan ilk Android ekranını yaz. Laptopunu getir, " +
                    "Android Studio kurulu olsun yeter.",
                organizer = "Yazılım Kulübü",
                category = EventCategory.ACADEMIC,
                date = today.plusDays(7),
                startTime = LocalTime.of(14, 0),
                endTime = LocalTime.of(17, 0),
                location = "Mühendislik Fakültesi · Lab 1",
                attendeeCount = 37,
                capacity = 40,
                coverImage = R.drawable.campus_event_compose,
                coverColors = 0xFF0C2E2A to 0xFF2E9E6E
            ),
            CampusEvent(
                id = "e12",
                title = "Satranç turnuvası",
                description = "10+5 hızlı satranç, İsviçre sistemi 6 tur. " +
                    "Her seviyeden oyuncuya açık.",
                organizer = "Satranç Kulübü",
                category = EventCategory.CLUB,
                date = today.plusDays(9),
                startTime = LocalTime.of(11, 0),
                endTime = LocalTime.of(16, 0),
                location = "Kütüphane · Etkinlik alanı",
                attendeeCount = 28,
                capacity = 48,
                coverImage = R.drawable.campus_event_chess,
                coverColors = 0xFF1E1E24 to 0xFF6E6A78
            ),
            CampusEvent(
                id = "e13",
                title = "24 saatlik kampüs hackathonu",
                description = "Ekibini kur, bir gecede uygulamanı çıkar. Pizza ve kahve " +
                    "sınırsız, uyku isteğe bağlı.",
                organizer = "Yazılım Kulübü",
                category = EventCategory.STUDENT,
                date = acmDay.minusDays(1),
                startTime = LocalTime.of(10, 0),
                endTime = LocalTime.of(23, 59),
                location = "İnovasyon Merkezi",
                attendeeCount = 96,
                capacity = 120,
                coverImage = R.drawable.campus_event_hackathon,
                coverColors = 0xFF140C2B to 0xFF5B3CC4
            ),
            // ACM431 week: the course's app presentations (yes, Yeddit is one of them)
            CampusEvent(
                id = "acm431-1",
                title = "ACM431 Uygulama Geliştirme Sunumları · 1. gün",
                description = "Mobil uygulama geliştirme dersinin final sunumları başlıyor. " +
                    "Her ekip uygulamasını canlı demo ile anlatıyor. Yeddit ekibi de " +
                    "sahnede: şu an kullandığın uygulamanın sunumunu kaçırma 😉",
                organizer = "ACM431 · Mobil Uygulama Geliştirme",
                category = EventCategory.ACADEMIC,
                date = acmDay,
                startTime = LocalTime.of(10, 0),
                endTime = LocalTime.of(17, 0),
                location = "Mühendislik Fakültesi · Amfi 1",
                attendeeCount = 64,
                coverImage = R.drawable.campus_event_acm1,
                coverColors = 0xFF3E0E16 to 0xFFB44A5A
            ),
            CampusEvent(
                id = "acm431-2",
                title = "ACM431 Uygulama Geliştirme Sunumları · 2. gün",
                description = "Sunumların ikinci günü. Kalan ekipler demolarını yapıyor, " +
                    "sorular ve geri bildirimler için herkes davetli.",
                organizer = "ACM431 · Mobil Uygulama Geliştirme",
                category = EventCategory.ACADEMIC,
                date = acmDay.plusDays(1),
                startTime = LocalTime.of(10, 0),
                endTime = LocalTime.of(16, 0),
                location = "Mühendislik Fakültesi · Amfi 1",
                attendeeCount = 58,
                coverImage = R.drawable.campus_event_acm2,
                coverColors = 0xFF16233F to 0xFF4E76B8
            ),
            CampusEvent(
                id = "acm431-award",
                title = "ACM431 Uygulama Yarışması · Ödül töreni",
                description = "Sunumların ardından jüri en iyi uygulamayı seçiyor. " +
                    "Kategoriler: en iyi tasarım, en iyi kullanıcı deneyimi ve yılın uygulaması.",
                organizer = "ACM431 · Mobil Uygulama Geliştirme",
                category = EventCategory.ACADEMIC,
                date = acmDay.plusDays(1),
                startTime = LocalTime.of(17, 0),
                endTime = LocalTime.of(18, 30),
                location = "Mühendislik Fakültesi · Fuaye",
                attendeeCount = 102,
                coverImage = R.drawable.campus_event_trophy,
                coverColors = 0xFF3B1F0A to 0xFFE6B655
            )
        )
    }

    private val campusInfo = CampusInfo(
        announcements = listOf(
            Announcement(
                id = "a1",
                title = "Final haftasında kütüphane 7/24 açık",
                body = "Final dönemi boyunca kütüphanenin 2. ve 3. katları " +
                    "gece de açık olacak. Öğrenci kartını yanında bulundur.",
                source = "Kütüphane",
                date = today.minusDays(1),
                isImportant = true
            ),
            Announcement(
                id = "a2",
                title = "Yemekhanede yeni vegan menü",
                body = "Her gün en az bir vegan ana yemek seçeneği sunuluyor.",
                source = "Sağlık, Kültür ve Spor",
                date = today.minusDays(3)
            ),
            Announcement(
                id = "a3",
                title = "Ders kayıt yenileme tarihleri",
                body = "Bahar dönemi kayıt yenileme tarihleri öğrenci bilgi " +
                    "sisteminde yayımlandı.",
                source = "Öğrenci İşleri",
                date = today.minusDays(5)
            )
        ),
        places = listOf(
            CampusPlace(
                id = "p1", name = "Merkez Kütüphane", category = InfoCategory.LIBRARY,
                location = "Merkez kampüs",
                hours = OpeningHours(
                    LocalTime.of(8, 0), LocalTime.MIDNIGHT,
                    LocalTime.of(10, 0), LocalTime.of(18, 0)
                ),
                note = "Grup çalışma odaları için rezervasyon gerekli"
            ),
            CampusPlace(
                id = "p2", name = "Yemekhane", category = InfoCategory.FOOD,
                location = "Sosyal Tesisler",
                hours = OpeningHours(LocalTime.of(11, 30), LocalTime.of(14, 30)),
                note = "Akşam yemeği 17:00–19:00 arası"
            ),
            CampusPlace(
                id = "p3", name = "Spor Salonu", category = InfoCategory.SPORTS,
                location = "Spor kompleksi",
                hours = OpeningHours(
                    LocalTime.of(7, 0), LocalTime.of(22, 0),
                    LocalTime.of(9, 0), LocalTime.of(20, 0)
                )
            ),
            CampusPlace(
                id = "p4", name = "Sağlık Merkezi", category = InfoCategory.HEALTH,
                location = "A blok zemin kat",
                hours = OpeningHours(LocalTime.of(8, 30), LocalTime.of(17, 30))
            ),
            CampusPlace(
                id = "p5", name = "Öğrenci İşleri", category = InfoCategory.ADMIN,
                location = "Rektörlük binası",
                hours = OpeningHours(LocalTime.of(9, 0), LocalTime.of(16, 30)),
                note = "Öğle arası 12:00–13:00"
            )
        ),
        shuttles = listOf(
            ShuttleLine(
                id = "s1", name = "Ring 1", route = "Ana kapı → Fakülteler → Yurtlar",
                departures = (8..22).map { LocalTime.of(it, 0) } +
                    (8..21).map { LocalTime.of(it, 30) }
            ),
            ShuttleLine(
                id = "s2", name = "Metro servisi", route = "Kampüs → En yakın metro durağı",
                departures = listOf(7, 8, 9, 12, 15, 17, 18, 19).map { LocalTime.of(it, 15) }
            )
        ),
        contacts = listOf(
            ImportantContact("Kampüs güvenlik", "0000 000 00 01"),
            ImportantContact("Sağlık merkezi", "0000 000 00 02"),
            ImportantContact("Öğrenci işleri", "0000 000 00 03")
        )
    )

    override suspend fun getEvents(): List<CampusEvent> {
        delay(networkDelayMs)
        return events.map { forCurrentUser(it) }
            .sortedWith(compareBy({ it.date }, { it.startTime }))
    }

    override suspend fun setJoined(eventId: String, joined: Boolean): CampusEvent {
        val event = find(eventId)
        if (joined && !event.isJoined && event.isFull) error("Etkinlik kontenjanı dolu")
        joinedBy.mark(eventId, joined)
        return find(eventId)
    }

    override suspend fun setSaved(eventId: String, saved: Boolean): CampusEvent {
        find(eventId)
        savedBy.mark(eventId, saved)
        return find(eventId)
    }

    private fun MutableMap<String, MutableSet<String>>.mark(eventId: String, on: Boolean) {
        val users = getOrPut(eventId) { mutableSetOf() }
        if (on) users.add(currentUserId()) else users.remove(currentUserId())
    }

    private fun forCurrentUser(event: CampusEvent): CampusEvent {
        val me = currentUserId()
        val joined = joinedBy[event.id].orEmpty()
        return event.copy(
            attendeeCount = event.attendeeCount + joined.size,
            isJoined = me in joined,
            isSaved = me in savedBy[event.id].orEmpty()
        )
    }

    private suspend fun find(eventId: String): CampusEvent {
        delay(networkDelayMs / 2)
        val event = events.firstOrNull { it.id == eventId } ?: error("Etkinlik bulunamadı")
        return forCurrentUser(event)
    }

    override suspend fun getCampusInfo(): CampusInfo {
        delay(networkDelayMs)
        return campusInfo
    }
}

// One shared demo repository for the whole app, tied to the logged-in user
object CampusRepositories {
    val demo: CampusRepository by lazy {
        DemoCampusRepository(currentUserId = { com.example.yeddit.data.repository.DemoRepositories.currentUser.id })
    }
}
