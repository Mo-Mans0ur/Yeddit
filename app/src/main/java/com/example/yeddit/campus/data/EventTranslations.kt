package com.example.yeddit.campus.data

import androidx.compose.runtime.Composable
import com.example.yeddit.auth.AuthLanguage
import com.example.yeddit.auth.currentAppLanguage

// English texts of the campus events, by event id. Turkish texts are in the repository.
private class EventText(val title: String, val description: String, val organizer: String, val location: String)

private val englishEvents = mapOf(
    "e1" to EventText("Campus photo walk", "Let's discover the autumn light of the campus together. Bring your phone or your camera.", "Photography Club", "In front of Fine Arts"),
    "e2" to EventText("Acoustic campus night", "Open mic night: bring your instrument, take the stage or just listen. Hot drinks are on the club.", "Music Club", "Social Facilities · Event hall"),
    "e3" to EventText("CTF night", "Bring your team or find one there. Web, crypto and forensics questions with hints for beginners.", "Information Security Club", "Faculty of Engineering · Lab 3"),
    "e4" to EventText("Master's abroad seminar", "Application calendar, scholarships and motivation letters. Q&A with graduates.", "Career Center", "Rectorate · Conference hall"),
    "e5" to EventText("Volleyball tournament", "Team registration is open until 10:00 on the event day. Everyone is welcome to watch!", "Sports Club", "Sports Hall"),
    "e6" to EventText("AI and ethics panel", "Academics and guests from the industry talk about the effects of AI on education and work.", "Philosophy Department", "Library · Seminar room"),
    "e7" to EventText("Card games tournament", "UNO, Catan and Monopoly Deal tables. Come alone and find a team at the table. The winner gets a gift from the club.", "Board Games Club", "Student Center · Game room"),
    "e8" to EventText("Campus nature hike", "An easy 5 km walk on the woodland path behind the campus. Don't forget comfortable shoes and water.", "Outdoor Sports Club", "Main gate (meeting point)"),
    "e9" to EventText("New Year campus market", "Handmade products by students, second-hand books and hot chocolate.", "Student Council", "Central lawn"),
    "e10" to EventText("Campus cinema: film night", "A cult science fiction film on the big screen. Popcorn is on the club, bring your blanket.", "Cinema Club", "Culture Center · Hall B"),
    "e11" to EventText("Jetpack Compose workshop", "Write your first Android screen from scratch. Bring your laptop with Android Studio installed.", "Software Club", "Faculty of Engineering · Lab 1"),
    "e12" to EventText("Chess tournament", "10+5 rapid chess, 6 rounds, Swiss system. Open to all levels.", "Chess Club", "Library · Event area"),
    "e13" to EventText("24-hour campus hackathon", "Build a team and ship your app in one night. Unlimited pizza and coffee, sleep is optional.", "Software Club", "Innovation Center"),
    "acm431-1" to EventText("ACM431 App Development Presentations · Day 1", "The final presentations of the mobile app development course begin. Every team shows its app with a live demo. The Yeddit team is on stage too: don't miss the presentation of the app you are using right now 😉", "ACM431 · Programming Mobile Devices", "Faculty of Engineering · Hall 1"),
    "acm431-2" to EventText("ACM431 App Development Presentations · Day 2", "Second day of the presentations. The remaining teams show their demos, everyone is welcome for questions and feedback.", "ACM431 · Programming Mobile Devices", "Faculty of Engineering · Hall 1"),
    "acm431-award" to EventText("ACM431 App Competition · Award ceremony", "After the presentations the jury picks the best app. Categories: best design, best user experience and app of the year.", "ACM431 · Programming Mobile Devices", "Faculty of Engineering · Foyer")
)

@Composable
fun CampusEvent.localized(): CampusEvent {
    if (currentAppLanguage() != AuthLanguage.EN) return this
    val text = englishEvents[id] ?: return this
    return copy(title = text.title, description = text.description, organizer = text.organizer, location = text.location)
}

@Composable
fun EventCategory.text(): String =
    if (currentAppLanguage() != AuthLanguage.EN) label
    else when (this) {
        EventCategory.STUDENT -> "Student event"
        EventCategory.CLUB -> "Club"
        EventCategory.ACADEMIC -> "Academic"
        EventCategory.SPORTS -> "Sports"
        EventCategory.MUSIC -> "Music"
        EventCategory.CAREER -> "Career"
    }
