package com.example.yeddit.campus

import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.EventCategory
import com.example.yeddit.campus.data.OpeningHours
import com.example.yeddit.campus.data.ShuttleLine
import com.example.yeddit.campus.events.filterEvents
import com.example.yeddit.campus.events.monthGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

class CampusLogicTest {

    private fun event(
        id: String,
        title: String,
        category: EventCategory,
        organizer: String = "Kulüp",
        saved: Boolean = false
    ) = CampusEvent(
        id = id, title = title, description = "", organizer = organizer,
        category = category, date = LocalDate.of(2026, 12, 4),
        startTime = LocalTime.of(10, 0), endTime = LocalTime.of(11, 0),
        location = "Kampüs", attendeeCount = 0, isSaved = saved
    )

    private val events = listOf(
        event("1", "Fotoğraf yürüyüşü", EventCategory.STUDENT, saved = true),
        event("2", "Akustik gece", EventCategory.MUSIC, organizer = "Müzik Kulübü"),
        event("3", "İstanbul gezisi", EventCategory.STUDENT)
    )

    @Test
    fun noFilters_returnsAll() {
        assertEquals(3, filterEvents(events, null, "", false).size)
    }

    @Test
    fun categoryFilter() {
        val result = filterEvents(events, EventCategory.MUSIC, "", false)
        assertEquals(listOf("2"), result.map { it.id })
    }

    @Test
    fun query_matchesOrganizer_caseInsensitive() {
        val result = filterEvents(events, null, "  MÜZİK ", false)
        assertEquals(listOf("2"), result.map { it.id })
    }

    @Test
    fun query_handlesTurkishDottedI() {
        val result = filterEvents(events, null, "istanbul", false)
        assertEquals(listOf("3"), result.map { it.id })
    }

    @Test
    fun onlySaved() {
        val result = filterEvents(events, null, "", true)
        assertEquals(listOf("1"), result.map { it.id })
    }

    @Test
    fun dateFilter() {
        val other = event("4", "Kart oyunları", EventCategory.CLUB)
            .copy(date = LocalDate.of(2026, 12, 10))
        val result = filterEvents(events + other, null, "", false, LocalDate.of(2026, 12, 10))
        assertEquals(listOf("4"), result.map { it.id })
    }

    @Test
    fun monthGrid_startsOnMonday() {
        // 1 December 2026 is a Tuesday -> one empty cell before it
        val weeks = monthGrid(YearMonth.of(2026, 12))
        assertNull(weeks[0][0])
        assertEquals(LocalDate.of(2026, 12, 1), weeks[0][1])
        assertTrue(weeks.all { it.size == 7 })
        assertEquals(31, weeks.flatten().count { it != null })
    }

    @Test
    fun openingHours_weekdayAndWeekend() {
        val hours = OpeningHours(LocalTime.of(9, 0), LocalTime.of(17, 0))
        val wednesdayNoon = LocalDateTime.of(2026, 12, 2, 12, 0)
        val wednesdayEvening = LocalDateTime.of(2026, 12, 2, 17, 0)
        val saturdayNoon = LocalDateTime.of(2026, 12, 5, 12, 0)
        assertTrue(hours.isOpenAt(wednesdayNoon))
        assertFalse(hours.isOpenAt(wednesdayEvening))
        assertFalse(hours.isOpenAt(saturdayNoon))
    }

    @Test
    fun openingHours_untilMidnight() {
        val hours = OpeningHours(LocalTime.of(8, 0), LocalTime.MIDNIGHT)
        assertTrue(hours.isOpenAt(LocalDateTime.of(2026, 12, 2, 23, 30)))
        assertFalse(hours.isOpenAt(LocalDateTime.of(2026, 12, 2, 7, 59)))
    }

    @Test
    fun shuttle_nextDeparture() {
        val line = ShuttleLine(
            "s", "Ring", "A → B",
            listOf(LocalTime.of(9, 0), LocalTime.of(8, 0), LocalTime.of(10, 0))
        )
        assertEquals(LocalTime.of(9, 0), line.nextDeparture(LocalTime.of(8, 1)))
        assertEquals(LocalTime.of(8, 0), line.nextDeparture(LocalTime.of(8, 0)))
        assertNull(line.nextDeparture(LocalTime.of(10, 1)))
    }
}
