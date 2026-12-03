package com.example.yeddit.campus.data

import androidx.annotation.DrawableRes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

// Turkish locale for case conversion and date names (İ/ı aware)
val TR: Locale = Locale.forLanguageTag("tr-TR")

// Event categories shown as filter chips on the events screen
enum class EventCategory(val label: String) {
    STUDENT("Öğrenci etkinliği"),
    CLUB("Kulüp"),
    ACADEMIC("Akademik"),
    SPORTS("Spor"),
    MUSIC("Müzik"),
    CAREER("Kariyer")
}

data class CampusEvent(
    val id: String,
    val title: String,
    val description: String,
    val organizer: String,
    val category: EventCategory,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val location: String,
    val attendeeCount: Int,
    val capacity: Int? = null,
    val priceTl: Int? = null, // null = free
    val isJoined: Boolean = false,
    val isSaved: Boolean = false,
    // Cover photo (drawable res id). Events without a photo use the gradient.
    @DrawableRes val coverImage: Int? = null,
    val coverColors: Pair<Long, Long> = 0xFF6B1F2B to 0xFFB5838D
) {
    val isFree: Boolean get() = priceTl == null || priceTl == 0
    val isFull: Boolean get() = capacity != null && attendeeCount >= capacity && !isJoined
}

enum class InfoCategory(val label: String) {
    LIBRARY("Kütüphane"),
    FOOD("Yemek"),
    SPORTS("Spor"),
    HEALTH("Sağlık"),
    ADMIN("Öğrenci İşleri"),
    TRANSPORT("Ulaşım")
}

// Opening hours for one place; weekendHours null = closed on weekends
data class OpeningHours(
    val weekdayOpen: LocalTime,
    val weekdayClose: LocalTime,
    val weekendOpen: LocalTime? = null,
    val weekendClose: LocalTime? = null
) {
    fun isOpenAt(dateTime: LocalDateTime): Boolean {
        val weekend = dateTime.dayOfWeek == DayOfWeek.SATURDAY ||
            dateTime.dayOfWeek == DayOfWeek.SUNDAY
        val open = if (weekend) weekendOpen else weekdayOpen
        val close = if (weekend) weekendClose else weekdayClose
        if (open == null || close == null) return false
        val time = dateTime.toLocalTime()
        // LocalTime.MIDNIGHT as close means "until end of day"
        return if (close == LocalTime.MIDNIGHT || close.isBefore(open)) {
            !time.isBefore(open) || time.isBefore(close)
        } else {
            !time.isBefore(open) && time.isBefore(close)
        }
    }

    fun label(): String {
        val weekday = "Hafta içi ${weekdayOpen.hhmm()}–${weekdayClose.hhmm()}"
        val weekend = if (weekendOpen != null && weekendClose != null) {
            "Hafta sonu ${weekendOpen.hhmm()}–${weekendClose.hhmm()}"
        } else {
            "Hafta sonu kapalı"
        }
        return "$weekday · $weekend"
    }
}

data class CampusPlace(
    val id: String,
    val name: String,
    val category: InfoCategory,
    val location: String,
    val hours: OpeningHours,
    val note: String? = null
)

data class Announcement(
    val id: String,
    val title: String,
    val body: String,
    val source: String,
    val date: LocalDate,
    val isImportant: Boolean = false
)

data class ShuttleLine(
    val id: String,
    val name: String,
    val route: String,
    val departures: List<LocalTime>
) {
    fun nextDeparture(now: LocalTime): LocalTime? =
        departures.sorted().firstOrNull { !it.isBefore(now) }
}

data class ImportantContact(
    val name: String,
    val phone: String
)

data class CampusInfo(
    val announcements: List<Announcement>,
    val places: List<CampusPlace>,
    val shuttles: List<ShuttleLine>,
    val contacts: List<ImportantContact>
)

// Figma uses the Turkish "17.30" style
internal fun LocalTime.hhmm(): String = "%02d.%02d".format(hour, minute)
