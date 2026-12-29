package com.example.yeddit.ui.feed.components

import com.example.yeddit.auth.appText
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.yeddit.R

@Composable
fun ForumBottomBar(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Triple("feed", appText("Feed", "Akış"), R.drawable.yeddit_ic_home),
        Triple("search", appText("Search", "Ara"), R.drawable.yeddit_ic_search),
        Triple("create", appText("Create post", "Gönderi oluştur"), R.drawable.yeddit_ic_plus),
        Triple("events", appText("Events", "Etkinlikler"), R.drawable.yeddit_ic_calendar),
        Triple("profile", appText("Profile", "Profil"), R.drawable.yeddit_ic_person)
    )

    Box(
        modifier.fillMaxWidth().padding(bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier
                .widthIn(max = 290.dp)
                .clip(CircleShape)
                .background(Color(0xFFC09595).copy(alpha = 0.84f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { (route, label, icon) ->
                val center = route == "create"

                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (center) Color(0xFF701F2B) else Color.Transparent)
                        .clickable { onSelect(route) },
                    contentAlignment = Alignment.Center
                ) {
                    // Like in Figma the selected tab has no white circle:
                    // home and calendar turn into filled maroon icons
                    val filled = when {
                        selected != route -> null
                        route == "feed" -> R.drawable.campus_ic_home_filled
                        route == "events" -> R.drawable.campus_ic_calendar_filled
                        else -> null
                    }
                    if (filled != null) {
                        Image(painterResource(filled), label, Modifier.size(23.dp))
                    } else {
                        // Generic person icon; users add their own photo in the profile
                        ForumIcon(
                            icon,
                            label,
                            tint = if (center) Color.White
                            else Color(0xFF701F2B)
                        )
                    }
                }
            }
        }
    }
}