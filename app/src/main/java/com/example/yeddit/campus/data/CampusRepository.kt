package com.example.yeddit.campus.data

// Data source for the campus events and campus information screens.
// DemoCampusRepository is used until the backend endpoints are ready.
interface CampusRepository {
    suspend fun getEvents(): List<CampusEvent>
    suspend fun setJoined(eventId: String, joined: Boolean): CampusEvent
    suspend fun setSaved(eventId: String, saved: Boolean): CampusEvent
    suspend fun getCampusInfo(): CampusInfo
}
