package com.example.yeddit.ui.feed.components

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
import androidx.compose.ui.unit.dp
import com.example.yeddit.R

@Composable
fun YedditBottomBar(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val tabs = listOf(
        Triple("feed", "Akış", R.drawable.yeddit_ic_home),
        Triple("search", "Ara", R.drawable.yeddit_ic_search),
        Triple("create", "Gönderi oluştur", R.drawable.yeddit_ic_plus),
        Triple("events", "Etkinlikler", R.drawable.yeddit_ic_calendar),
        Triple("profile", "Profil", R.drawable.yeddit_ic_person)
    )
    Box(modifier
        .fillMaxWidth()
        .padding(bottom = 8.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .widthIn(max = 310.dp)
                .clip(CircleShape)
                .background(ForumRose)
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
                        .background(
                            if (center) ForumWine else if (selected == route) Color.White.copy(alpha = .30f) else Color.Transparent
                        )
                        .clickable { onSelect(route) }, contentAlignment = Alignment.Center
                ) {
                    ForumIcon(icon, label, tint = if (center) Color.White else ForumWine)
                }
            }
        }
    }
}
