package com.example.yeddit.campus.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yeddit.campus.data.CampusEvent
import com.example.yeddit.campus.data.CampusRepository
import com.example.yeddit.campus.data.DemoCampusRepository
import com.example.yeddit.campus.data.EventCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class EventsViewModel(
    private val repository: CampusRepository = DemoCampusRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventsUiState())
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val events = repository.getEvents()
                _uiState.update { it.copy(isLoading = false, events = events) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Etkinlikler yüklenemedi")
                }
            }
        }
    }

    fun selectCategory(category: EventCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun toggleOnlySaved() {
        _uiState.update { it.copy(onlySaved = !it.onlySaved) }
    }

    // Tapping the selected day again clears the filter
    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = if (it.selectedDate == date) null else date,
                visibleMonth = YearMonth.from(date)
            )
        }
    }

    fun clearDate() {
        _uiState.update { it.copy(selectedDate = null) }
    }

    fun showMonth(month: YearMonth) {
        _uiState.update { it.copy(visibleMonth = month) }
    }

    fun toggleJoin(eventId: String) {
        val event = findEvent(eventId) ?: return
        mutate(eventId) { repository.setJoined(eventId, !event.isJoined) }
    }

    fun toggleSaved(eventId: String) {
        val event = findEvent(eventId) ?: return
        mutate(eventId) { repository.setSaved(eventId, !event.isSaved) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun findEvent(eventId: String): CampusEvent? =
        _uiState.value.events.firstOrNull { it.id == eventId }

    // Runs one update per event at a time and swaps the result into the list
    private fun mutate(eventId: String, action: suspend () -> CampusEvent) {
        if (eventId in _uiState.value.pendingEventIds) return
        _uiState.update { it.copy(pendingEventIds = it.pendingEventIds + eventId) }
        viewModelScope.launch {
            try {
                val updated = action()
                _uiState.update { state ->
                    state.copy(
                        events = state.events.map { if (it.id == eventId) updated else it },
                        pendingEventIds = state.pendingEventIds - eventId
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        pendingEventIds = it.pendingEventIds - eventId,
                        errorMessage = e.message ?: "İşlem tamamlanamadı"
                    )
                }
            }
        }
    }
}
