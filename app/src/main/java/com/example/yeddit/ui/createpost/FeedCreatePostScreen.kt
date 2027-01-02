package com.example.yeddit.ui.createpost

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.ui.feed.PostDraft
import com.example.yeddit.ui.photos.GallerySheet
import com.example.yeddit.ui.photos.GalleryKind
import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.data.model.*
import com.example.yeddit.ui.feed.components.*

@Composable
fun FeedCreatePostScreen(user: User, onBack: () -> Unit, draft: PostDraft, onDraftChange: (PostDraft) -> Unit,
    onPublish: (String, List<String>, Category, Boolean, String?) -> Unit) {
    val content = draft.content
    val tags = draft.tags
    val commentsEnabled = draft.commentsEnabled
    val uri = draft.imageUri
    var tagInput by rememberSaveable { mutableStateOf("") }
    var addTag by rememberSaveable { mutableStateOf(false) }
    var categoryMenu by remember { mutableStateOf(false) }
    var showGallery by rememberSaveable { mutableStateOf(false) }
    if (showGallery) GallerySheet(GalleryKind.POST, onDismiss = { showGallery = false }) { picked ->
        onDraftChange(draft.copy(imageUri = picked))
        showGallery = false
    }
    Scaffold(containerColor = ForumBg, topBar = {
        Column(Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ForumBackButton(onBack)
                Spacer(Modifier.width(12.dp))
                Column { Text(appText("Share something", "Bir şey paylaş"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge); Text(appText("Your draft is kept on this screen", "Taslak bu ekranda korunur"), color = ForumMuted, style = MaterialTheme.typography.bodySmall) }
            }
            HorizontalDivider(color = themed(Color.White, DarkPalette.Line))
        }
    }, bottomBar = {
        Box(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp)) {
            Button(onClick = { onPublish(content, tags, draft.category, commentsEnabled, uri) }, enabled = content.isNotBlank() || uri != null, shape = CircleShape, colors = forumButtonColors(), modifier = Modifier.fillMaxWidth().height(50.dp)) { ForumIcon(R.drawable.yeddit_ic_send, null, tint = Color.White); Spacer(Modifier.width(8.dp)); Text(appText("Share", "Paylaş")) }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForumAvatar(user.displayName, userId = user.id); Spacer(Modifier.width(10.dp)); Column { Text(user.displayName, fontWeight = FontWeight.Bold); Text(appText("Your personal account", "Kişisel hesabın"), color = ForumMuted, style = MaterialTheme.typography.bodySmall) }
            }
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = ForumWhite)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(appText("What do you want to share?", "Ne paylaşmak istersin?"), color = ForumWine, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    TextField(value = content, onValueChange = { if (it.length <= 2000) onDraftChange(draft.copy(content = it)) }, placeholder = { Text(appText("Write something...", "Bir şeyler yaz...")) }, minLines = 5, maxLines = 10, modifier = Modifier.fillMaxWidth(), colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                    if (uri != null) {
                        ForumPhoto(Post("draft", user, "", "", Category.GENERAL, "", imageUri = uri))
                        TextButton(onClick = { onDraftChange(draft.copy(imageUri = null)) }) { Text(appText("Remove photo", "Görseli kaldır")) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showGallery = true }) { ForumIcon(R.drawable.yeddit_ic_photo, appText("Add photo", "Fotoğraf ekle")) }
                        IconButton(onClick = { showGallery = true }) { ForumIcon(R.drawable.yeddit_ic_attach, appText("Add image", "Görsel ekle")) }
                        IconButton(onClick = { if (content.length <= 1997) onDraftChange(draft.copy(content = content + " 😊")) }) { ForumIcon(R.drawable.yeddit_ic_smile, appText("Add emoji", "Emoji ekle")) }
                        Spacer(Modifier.weight(1f)); Text("${content.length} / 2.000", color = ForumMuted, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) { Text(appText("Tags", "Etiketler"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium); Spacer(Modifier.weight(1f)); Text(appText("Up to 3 tags · ${tags.size}/3", "En fazla 3 etiket · ${tags.size}/3"), color = ForumMuted, style = MaterialTheme.typography.labelSmall) }
            Card(colors = CardDefaults.cardColors(containerColor = ForumWhite), shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("#", color = ForumWine, fontWeight = FontWeight.Bold)
                    LazyRow(Modifier.weight(1f).padding(horizontal = 6.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(tags) { tag -> InputChip(selected = true, onClick = { onDraftChange(draft.copy(tags = tags.filterNot { it == tag })) }, label = { Text("#$tag ×") }) }
                    }
                    IconButton(onClick = { addTag = true }, enabled = tags.size < 3) { ForumIcon(R.drawable.yeddit_ic_plus, appText("Add tag", "Etiket ekle")) }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = ForumWhite), shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    ForumIcon(R.drawable.yeddit_ic_comment, null); Spacer(Modifier.width(8.dp)); Text(appText("Everyone can comment", "Herkes yorum yapabilir"), Modifier.weight(1f)); Switch(checked = commentsEnabled, onCheckedChange = { onDraftChange(draft.copy(commentsEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = ForumButton, checkedThumbColor = Color.White))
                }
            }
            Box {
                OutlinedButton(onClick = { categoryMenu = true }) { Text(appText("Category: ", "Kategori: ") + draft.category.text()) }
                DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                    Category.entries.filter { it != Category.ALL }.forEach { cat -> DropdownMenuItem(text = { Text(cat.text()) }, onClick = { onDraftChange(draft.copy(category = cat)); categoryMenu = false }) }
                }
            }
        }
    }
    if (addTag) AlertDialog(onDismissRequest = { addTag = false }, title = { Text(appText("Add tag", "Etiket ekle")) }, text = { OutlinedTextField(tagInput, { if (it.length <= 32) tagInput = it }, singleLine = true, label = { Text(appText("Tag", "Etiket")) }) }, confirmButton = { TextButton(onClick = { val clean = tagInput.trim().removePrefix("#").replace(Regex("\\s+"), ""); if (clean.isNotBlank() && tags.size < 3 && tags.none { it.equals(clean, true) }) onDraftChange(draft.copy(tags = tags + clean)); tagInput = ""; addTag = false }, enabled = tagInput.isNotBlank()) { Text(appText("Add", "Ekle")) } }, dismissButton = { TextButton(onClick = { addTag = false }) { Text(appText("Cancel", "Vazgeç")) } })
}
