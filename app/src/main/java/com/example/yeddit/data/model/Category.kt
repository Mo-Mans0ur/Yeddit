package com.example.yeddit.data.model

import androidx.compose.runtime.Composable
import com.example.yeddit.auth.appText

enum class Category(val displayName: String) {
    ALL("Tümü"),
    GENERAL("Genel"),
    COURSES("Dersler"),
    EVENTS("Etkinlikler"),
    QUESTIONS("Sorular")
}

@Composable
fun Category.text(): String = when (this) {
    Category.ALL -> appText("All", displayName)
    Category.GENERAL -> appText("General", displayName)
    Category.COURSES -> appText("Courses", displayName)
    Category.EVENTS -> appText("Events", displayName)
    Category.QUESTIONS -> appText("Questions", displayName)
}
