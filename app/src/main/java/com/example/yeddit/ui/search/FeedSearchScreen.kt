package com.example.yeddit.ui.search

import com.example.yeddit.data.model.text
import com.example.yeddit.auth.sampleText
import com.example.yeddit.auth.appText
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.R
import com.example.yeddit.data.model.Category
import com.example.yeddit.data.model.Post
import com.example.yeddit.data.repository.DemoRepositories
import com.example.yeddit.ui.feed.FeedUiState
import com.example.yeddit.ui.feed.components.*

private data class SearchPerson(
    val name: String,
    val department: String,
    val club: String,
    val followsYou: Boolean = false
)
private data class SearchClub(val name: String, val description: String, val field: String)
private val people = listOf(
    SearchPerson("Zeynep Kaya", "Psikoloji", "Sinema Kulübü"),
    SearchPerson("Ece Şahin", "Mimarlık", "Fotoğraf Kulübü"),
    SearchPerson("Ahmet Faruk Aydın", "İletişim Fak.", ""),
    SearchPerson("Mert Demir", "Bilgisayar Mühendisliği", "Yazılım Kulübü", followsYou = true)
)
private val clubs = listOf(
    SearchClub("Fotoğraf Kulübü", "Kampüsü birlikte keşfet", "Sanat ve yaratıcılık"),
    SearchClub("Yazılım Kulübü", "Birlikte üret, birlikte öğren", "Teknoloji ve yazılım"),
    SearchClub("Sinema Kulübü", "Her film, yeni bir bakış açısı", "Sinema ve kültür"),
    SearchClub("Müzik Kulübü", "Kampüsün ritmine katıl", "Müzik ve sahne"),
    SearchClub("Girişimcilik Kulübü", "Fikrini birlikte büyüt", "İnovasyon ve girişimcilik")
)

@Composable
fun FeedSearchScreen(state: FeedUiState, onQuery: (String) -> Unit,
    onCategory: (Category) -> Unit, onOpenPost: (String) -> Unit, onEvents: () -> Unit,
    onOpenProfile: (String) -> Unit = {}) {
    var tab by rememberSaveable { mutableStateOf("Tümü") }
    var categoryMenu by remember { mutableStateOf(false) }

    // Follows and club memberships come from the shared social repository,
    // so they match the profile pages and follower counts
    val social = DemoRepositories.social
    social.version.intValue // re-read after follow / unfollow
    fun idOf(name: String) = social.profileByName(name)?.id
    fun isFollowing(name: String) = idOf(name)?.let { social.isFollowing(it) } == true
    fun toggleFollow(name: String) { idOf(name)?.let { social.toggleFollow(it) } }
    fun openProfile(name: String) { idOf(name)?.let(onOpenProfile) }

    val query = state.search.trim().removePrefix("#")
    val isBlank = query.isBlank()
    val matchesPeople = people.filter { isBlank || "${it.name} ${it.department} ${it.club}".contains(query, true) }
    val matchesClubs = clubs.filter { isBlank || "${it.name} ${it.description} ${it.field}".contains(query, true) }
    val matchesPosts = if (isBlank) state.visiblePosts.sortedBy { when (it.id) { "demo-walk" -> 0; "demo-mert" -> 1; "demo-music" -> 2; else -> 3 } } else state.visiblePosts
    val tabs = listOf("Tümü", "Kişiler", "Kulüpler", "Gönderiler")
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(top = 9.dp, bottom = 18.dp)) {
        item {
            Text(appText("Search", "Ara"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = ForumInk)
            Spacer(Modifier.height(8.dp))
            TextField(value = state.search, onValueChange = onQuery, singleLine = true,
                placeholder = { Text(appText("Search people, clubs or posts", "Kişi, kulüp veya gönderi ara"), fontSize = 13.sp) },
                leadingIcon = { ForumIcon(R.drawable.yeddit_ic_search, null) },
                trailingIcon = { if (state.search.isNotEmpty()) IconButton(onClick = { onQuery("") }) { ForumIcon(R.drawable.yeddit_ic_close, appText("Clear search", "Aramayı temizle")) } },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp),
                colors = TextFieldDefaults.colors(focusedContainerColor = ForumWhite, unfocusedContainerColor = ForumWhite, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                tabs.forEach { value -> SearchPill(tabText(value), tab == value) { tab = value; onCategory(Category.ALL) } }
            }
        }
        if (tab == "Tümü" && isBlank) {
            item { SearchHeading(appText("Recent searches", "Son aramalar")) }
            item { SearchCard(Modifier.clickable { onQuery("Kütüphane"); tab = "Gönderiler" }) { Row(verticalAlignment = Alignment.CenterVertically) { ForumIcon(R.drawable.yeddit_ic_search, null); Spacer(Modifier.width(8.dp)); Text("Kütüphane", style = MaterialTheme.typography.bodyMedium) } } }
            item { SearchHeading(appText("Popular on campus", "Kampüste popüler")) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("#vizehaftası", "#kampüs", "#fotoğraf").forEach { tag -> SearchPill(tag, false) { onQuery(tag); tab = "Gönderiler" } } } }
            item { SearchHeading(appText("Clubs to discover", "Keşfedilecek kulüpler")) }
            item {
                val club = clubs.first()
                ClubRow(
                    club = club,
                    isJoined = isFollowing(club.name),
                    onOpen = { openProfile(club.name) },
                    onToggle = { toggleFollow(club.name) }
                )
            }
            item { SearchHeading(appText("An event for you", "Senin için bir etkinlik")) }
            item {
                SearchCard(Modifier.clickable(onClick = onEvents)){
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.yeddit_demo_walk), appText("Campus walk", "Kampüs yürüyüşü"), Modifier.size(width = 90.dp, height = 106.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(appText("PHOTOGRAPHY CLUB", "FOTOĞRAF KULÜBÜ"), color = ForumWine, fontSize = 10.sp)
                            Text(appText("Campus photo walk", "Kampüste fotoğraf yürüyüşü"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(appText("This week", "Bu hafta") + " · 17.30–19.00", color = ForumMuted, fontSize = 12.sp)
                            Text(appText("In front of Fine Arts", "Güzel Sanatlar önü"), color = ForumMuted, fontSize = 12.sp)
                            Text(appText("Free  →", "Ücretsiz  →"), color = ForumWine, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            if (tab == "Kişiler" || tab == "Tümü") {
                item { SearchHeading(appText("People on campus", "Kampüsten kişiler"), appText("People you may know or want to connect with.", "Tanıyor olabileceğin veya etkileşim kurmak isteyebileceğin insanlar.")) }
                if (matchesPeople.isEmpty()) item { EmptyResult() }
                else items(if (tab == "Tümü") matchesPeople.take(2).size else matchesPeople.size) { index ->
                    val person = matchesPeople[index]
                    PersonRow(
                        person = person,
                        isFollowing = isFollowing(person.name),
                        followsYou = idOf(person.name)?.let { social.followsMe(it) } == true,
                        onOpen = { openProfile(person.name) },
                        onToggle = { toggleFollow(person.name) }
                    )
                }
            }
            if (tab == "Kulüpler" || tab == "Tümü") {
                item { SearchHeading(appText("Clubs to discover", "Keşfedilecek kulüpler"), appText("Join what interests you and connect with the campus.", "İlgi alanına katıl, kampüsle bağ kur.")) }
                if (matchesClubs.isEmpty()) item { EmptyResult() }
                else items(if (tab == "Tümü") matchesClubs.take(2).size else matchesClubs.size) { index ->
                    val club = matchesClubs[index]
                    ClubRow(
                        club = club,
                        isJoined = isFollowing(club.name),
                    onOpen = { openProfile(club.name) },
                        onToggle = { toggleFollow(club.name) }
                    )
                }
            }
            if (tab == "Gönderiler" || tab == "Tümü") {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { SearchHeading(appText("Posts from campus", "Kampüsten gönderiler"), appText("Discover what the campus is talking about.", "Kampüsün gündemini ve paylaşımlarını keşfet.")) }
                        Box {
                            TextButton(onClick = { categoryMenu = true }) { Text(if (state.selectedCategory == Category.ALL) appText("Category", "Kategori") else state.selectedCategory.text(), fontSize = 11.sp) }
                            DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                                Category.entries.forEach { category -> DropdownMenuItem(text = { Text(category.text()) }, onClick = { onCategory(category); categoryMenu = false }) }
                            }
                        }
                    }
                }
                if (matchesPosts.isEmpty()) item { EmptyResult() }
                else items(matchesPosts.size, key = { "search-${matchesPosts[it].id}" }) { index ->
                    SearchPostRow(matchesPosts[index], onOpenPost, onQuery = { onQuery(it); tab = "Gönderiler" }, onOpenProfile = onOpenProfile)
                }
            }
        }
    }
}

@Composable private fun SearchHeading(title: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 8.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = ForumInk, style = MaterialTheme.typography.titleSmall)
        if (subtitle != null) Text(subtitle, color = ForumMuted, style = MaterialTheme.typography.bodySmall)
    }
}
@Composable private fun SearchPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(shape = CircleShape, color = if (selected) ForumWine else ForumWhite, modifier = Modifier.clip(CircleShape).clickable(onClick = onClick)) {
        Text(label, color = if (selected) Color.White else ForumWine, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), maxLines = 1)
    }
}
@Composable private fun SearchCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().then(modifier), color = ForumWhite, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp)) { content() }
    }
}
@Composable private fun PersonRow(
    person: SearchPerson,
    isFollowing: Boolean,
    onToggle: () -> Unit,
    followsYou: Boolean = person.followsYou,
    onOpen: () -> Unit = {}
) {
    SearchCard(Modifier.clickable(onClick = onOpen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ForumAvatar(person.name); Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(person.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                if (person.department.isNotBlank()) Text(sampleText(person.department), color = ForumMuted, fontSize = 11.sp)
                if (person.club.isNotBlank()) Text(sampleText(person.club), color = ForumWine, fontSize = 11.sp)
            }
            val label = when {
                isFollowing -> appText("Following", "Takip ediliyor")
                followsYou -> appText("Follow back", "Sen de takip et")
                else -> appText("Follow", "Takip et")
            }
            SearchAction(label, onToggle)
        }
    }
}
@Composable private fun ClubRow(
    club: SearchClub,
    isJoined: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit = {}
) {
    SearchCard(Modifier.clickable(onClick = onOpen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ForumAvatar(club.name); Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(sampleText(club.name), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(sampleText(club.description), color = ForumMuted, fontSize = 11.sp)
                Text(sampleText(club.field), color = ForumWine, fontSize = 11.sp)
            }
            SearchAction(if (isJoined) appText("Joined", "Katıldın") else appText("Join", "Katıl"), onToggle)
        }
    }
}
@Composable private fun SearchAction(label: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = ForumWine,
        modifier = Modifier.clip(CircleShape).clickable(onClick = onClick)
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = Color.White, fontSize = 11.sp, maxLines = 1)
    }
}
@Composable private fun SearchPostRow(post: Post, onOpenPost: (String) -> Unit, onQuery: (String) -> Unit, onOpenProfile: (String) -> Unit) {
    SearchCard(Modifier.clickable { onOpenPost(post.id) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ForumAvatar(post.author.displayName, Modifier.size(34.dp).clickable { onOpenProfile(post.author.id) }, post.author.id); Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(sampleText(post.author.displayName), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(sampleText(post.createdAt) + " · " + sampleText(post.authorSubtitle).ifBlank { post.category.text() }, color = ForumMuted, fontSize = 11.sp)
            }
        }
        if (post.content.isNotBlank()) Text(post.content, modifier = Modifier.padding(vertical = 7.dp), style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis)
        ForumPhoto(post)
        if (post.tags.isNotEmpty()) Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            post.tags.take(3).forEach { tag -> Text("#$tag", color = ForumWine, fontSize = 11.sp, modifier = Modifier.clickable { onQuery(tag) }) }
        }
    }
}
// Tab names are kept in Turkish in the state, this is only what is shown
@Composable private fun tabText(tab: String): String = when (tab) {
    "Kişiler" -> appText("People", tab)
    "Kulüpler" -> appText("Clubs", tab)
    "Gönderiler" -> appText("Posts", tab)
    else -> appText("All", tab)
}
@Composable private fun EmptyResult() { Text(appText("No results found.", "Sonuç bulunamadı."), color = ForumMuted, modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodyMedium) }
