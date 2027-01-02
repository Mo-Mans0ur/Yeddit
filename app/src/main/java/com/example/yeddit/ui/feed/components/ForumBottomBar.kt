package com.example.yeddit.ui.feed.components

import androidx.compose.ui.graphics.ColorFilter
import com.example.yeddit.ui.theme.AppTheme
import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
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
import com.example.yeddit.ui.photos.ProfilePhotos
import com.example.yeddit.ui.photos.UriImage

@Composable
fun ForumBottomBar(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    userId: String? = null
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
                .width(257.dp)
                .height(48.dp)
                .clip(CircleShape)
                .background(themed(Color(0xFFC09595).copy(alpha = 0.84f), DarkPalette.NavBar.copy(alpha = 0.94f)))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEach { (route, label, icon) ->
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(route) },
                    contentAlignment = Alignment.Center
                ) {
                    val isSelected = selected == route
                    val photo = if (route == "profile" && userId != null) ProfilePhotos.avatar(userId) else null
                    when {
                        route == "create" -> Box(
                            Modifier.size(36.dp).clip(CircleShape).background(ForumButton),
                            contentAlignment = Alignment.Center
                        ) { ForumIcon(icon, label, tint = Color.White) }

                        // The user's own photo, or a person icon until one is chosen
                        photo != null -> UriImage(photo, label, Modifier.size(24.dp).clip(CircleShape))

                        // The open page has a filled icon, no circle behind it
                        isSelected && route == "feed" ->
                            Image(painterResource(if (AppTheme.isDark) R.drawable.campus_ic_home_filled_dark else R.drawable.campus_ic_home_filled), label, Modifier.size(24.dp))
                        isSelected && route == "events" ->
                            Image(painterResource(if (AppTheme.isDark) R.drawable.campus_ic_calendar_filled_dark else R.drawable.campus_ic_calendar_filled), label, Modifier.size(24.dp))
                        isSelected && route == "search" ->
                            Image(painterResource(R.drawable.yeddit_ic_search_bold), label, Modifier.size(23.dp),
                                colorFilter = if (AppTheme.isDark) ColorFilter.tint(DarkPalette.Text) else null)

                        else -> ForumIcon(icon, label)
                    }
                }
            }
        }
    }
}
