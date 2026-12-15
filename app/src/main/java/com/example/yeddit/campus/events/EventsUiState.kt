package com.example.yeddit.campus.events

import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.EventCategory
import com.example.yeddit.campus.data.TR
import java.time.LocalDate
import java.time.YearMonth

data class EventsUiState(
    val isLoading: Boolean = true,
    val events: List<CampusEvent> = emptyList(),
    val selectedCategory: EventCategory? = null, // null = "Tümü"
    val query: String = "",
    val onlySaved: Boolean = false,
    val visibleMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,         // null = all upcoming events
    val pendingEventIds: Set<String> = emptySet(),
    val errorMessage: String? = null
) {
    val visibleEvents: List<CampusEvent>
        get() = filterEvents(events, selectedCategory, query, onlySaved, selectedDate)

    // Days of the visible month that have at least one event (calendar dots)
    val eventDays: Set<LocalDate>
        get() = events.map { it.date }.filter { YearMonth.from(it) == visibleMonth }.toSet()
}

// Pure function so it can be unit tested without coroutines
fun filterEvents(
    events: List<CampusEvent>,
    category: EventCategory?,
    query: String,
    onlySaved: Boolean,
    date: LocalDate? = null
): List<CampusEvent> {
    val q = query.trim().lowercase(TR)
    return events.filter { event ->
        (category == null || event.category == category) &&
            (!onlySaved || event.isSaved) &&
            (date == null || event.date == date) &&
            (q.isEmpty() ||
                event.title.lowercase(TR).contains(q) ||
                event.organizer.lowercase(TR).contains(q) ||
                event.location.lowercase(TR).contains(q))
    }
}
