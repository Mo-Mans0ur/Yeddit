package com.example.yeddit.campus.data

import com.example.yeddit.R
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

// In-memory sample data. Dates are relative to today so the demo always
// shows upcoming events. Phone numbers are placeholders, not real numbers.
class DemoCampusRepository(
    private val today: LocalDate = LocalDate.now(),
    private val networkDelayMs: Long = 400
) : CampusRepository {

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
            coverColors = 0xFF8C4A2F to 0xFFE0A458,
            isSaved = true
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
            isSaved = true,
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
                coverColors = 0xFF6B1F2B to 0xFFE6B655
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
        return events.sortedWith(compareBy({ it.date }, { it.startTime }))
    }

    override suspend fun setJoined(eventId: String, joined: Boolean): CampusEvent =
        update(eventId) { event ->
            if (event.isJoined == joined) return@update event
            if (joined && event.isFull) error("Etkinlik kontenjanı dolu")
            event.copy(
                isJoined = joined,
                attendeeCount = event.attendeeCount + if (joined) 1 else -1
            )
        }

    override suspend fun setSaved(eventId: String, saved: Boolean): CampusEvent =
        update(eventId) { it.copy(isSaved = saved) }

    override suspend fun getCampusInfo(): CampusInfo {
        delay(networkDelayMs)
        return campusInfo
    }

    private suspend fun update(
        eventId: String,
        transform: (CampusEvent) -> CampusEvent
    ): CampusEvent {
        delay(networkDelayMs / 2)
        val index = events.indexOfFirst { it.id == eventId }
        require(index >= 0) { "Etkinlik bulunamadı" }
        val updated = transform(events[index])
        events[index] = updated
        return updated
    }
}
