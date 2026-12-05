package com.example.yeddit.ui.createpost

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.data.model.*
import com.example.yeddit.ui.feed.components.*

@Composable
fun FeedCreatePostScreen(
    user: User, onBack: () -> Unit,
    onPublish: (String, List<String>, Category, Boolean, String?) -> Unit
) {
    var content by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var tagInput by rememberSaveable { mutableStateOf("") }
    var commentsEnabled by rememberSaveable { mutableStateOf(true) }
    var categoryName by rememberSaveable { mutableStateOf(Category.GENERAL.name) }
    var uri by rememberSaveable { mutableStateOf<String?>(null) }
    var addTag by rememberSaveable { mutableStateOf(false) }
    var categoryMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected ->
            if (selected != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        selected,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                uri = selected.toString()
            }
        }
    Scaffold(containerColor = ForumBg, topBar = {
        Column(Modifier
            .fillMaxWidth()
            .statusBarsPadding()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledIconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = ForumWine)
                ) { ForumIcon(R.drawable.yeddit_ic_back, "Akışa dön", tint = Color.White) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Bir şey paylaş",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    ); Text(
                    "Taslağın bu ekran açıkken korunur",
                    color = ForumMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                }
            }
            HorizontalDivider(color = ForumWhite)
        }
    }, bottomBar = {
        Box(Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp)) {
            Button(
                onClick = {
                    onPublish(
                        content,
                        tags.toList(),
                        Category.valueOf(categoryName),
                        commentsEnabled,
                        uri
                    )
                },
                enabled = content.isNotBlank() || uri != null,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                ForumIcon(
                    R.drawable.yeddit_ic_send,
                    null,
                    tint = Color.White
                ); Spacer(Modifier.width(8.dp)); Text("Paylaş")
            }
        }
    }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ForumAvatar(user.displayName); Spacer(Modifier.width(10.dp)); Column {
                Text(
                    user.displayName,
                    fontWeight = FontWeight.Bold
                ); Text(
                "Kişisel hesabım",
                color = ForumMuted,
                style = MaterialTheme.typography.bodySmall
            )
            }
            }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ForumWhite)
            ) {
                Column(Modifier
                    .fillMaxWidth()
                    .padding(14.dp)) {
                    Text(
                        "Ne paylaşmak istersin?",
                        color = ForumWine,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextField(
                        value = content,
                        onValueChange = { if (it.length <= 2000) content = it },
                        placeholder = { Text("Bir şeyler yaz...") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    if (uri != null) {
                        ForumPhoto(
                            Post(
                                "draft",
                                user,
                                "",
                                "",
                                Category.GENERAL,
                                "",
                                imageUri = uri
                            )
                        )
                        TextButton(onClick = { uri = null }) { Text("Görseli kaldır") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { picker.launch(arrayOf("image/*")) }) {
                            ForumIcon(
                                R.drawable.yeddit_ic_photo,
                                "Fotoğraf ekle"
                            )
                        }
                        TextButton(onClick = { if (content.length < 1998) content += " 😊" }) {
                            Text(
                                "☺",
                                color = ForumWine
                            )
                        }
                        Spacer(Modifier.weight(1f)); Text(
                        "${content.length} / 2.000",
                        color = ForumMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Etiketler",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                ); Spacer(Modifier.weight(1f)); Text(
                "En fazla 3 etiket · ${tags.size}/3",
                color = ForumMuted,
                style = MaterialTheme.typography.labelSmall
            )
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = ForumWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", color = ForumWine, fontWeight = FontWeight.Bold)
                    LazyRow(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(tags) { tag ->
                            InputChip(
                                selected = true,
                                onClick = { tags = ArrayList(tags.filterNot { it == tag }) },
                                label = { Text("#$tag ×") })
                        }
                    }
                    IconButton(
                        onClick = { addTag = true },
                        enabled = tags.size < 3
                    ) { ForumIcon(R.drawable.yeddit_ic_plus, "Etiket ekle") }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = ForumWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ForumIcon(
                        R.drawable.yeddit_ic_comment,
                        null
                    ); Spacer(Modifier.width(8.dp)); Text(
                    "Herkes yorum yapabilir",
                    Modifier.weight(1f)
                ); Switch(checked = commentsEnabled, onCheckedChange = { commentsEnabled = it })
                }
            }
            Box {
                OutlinedButton(onClick = {
                    categoryMenu = true
                }) { Text("Kategori: ${Category.valueOf(categoryName).displayName}") }
                DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                    Category.entries.filter { it != Category.ALL }.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.displayName) },
                            onClick = { categoryName = cat.name; categoryMenu = false })
                    }
                }
            }
        }
    }
    if (addTag) AlertDialog(
        onDismissRequest = { addTag = false },
        title = { Text("Etiket ekle") },
        text = {
            OutlinedTextField(
                tagInput,
                { if (it.length <= 32) tagInput = it },
                singleLine = true,
                label = { Text("Etiket") })
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = tagInput.trim().removePrefix("#").replace(
                    Regex("\\s+"),
                    ""
                ); if (clean.isNotBlank() && tags.size < 3 && tags.none {
                    it.equals(
                        clean,
                        true
                    )
                }) tags = ArrayList(tags + clean); tagInput = ""; addTag = false
            }, enabled = tagInput.isNotBlank()) { Text("Ekle") }
        },
        dismissButton = { TextButton(onClick = { addTag = false }) { Text("Vazgeç") } })
}
