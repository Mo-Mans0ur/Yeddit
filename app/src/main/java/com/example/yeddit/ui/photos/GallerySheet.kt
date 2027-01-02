package com.example.yeddit.ui.photos

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.AppButton
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.AppAccent
import com.example.yeddit.AppBackground
import com.example.yeddit.R
import com.example.yeddit.auth.appText
import kotlinx.coroutines.launch

enum class GalleryKind { COVER, AVATAR, POST }

private data class GalleryPhoto(val name: String, val resId: Int)

// Every drawable named gallery_* is shown automatically. To add a real campus
// photo, put it into res/drawable-nodpi as gallery_<name>.jpg.
private val galleryPhotos: List<GalleryPhoto> by lazy {
    R.drawable::class.java.fields
        .filter { it.name.startsWith("gallery_") }
        .map { GalleryPhoto(it.name, it.getInt(null)) }
        .sortedBy { it.name }
}

private val campusPhotos = listOf(
    GalleryPhoto("campus_event_walk", R.drawable.campus_event_walk),
    GalleryPhoto("campus_event_concert", R.drawable.campus_event_concert)
)

private fun photosFor(kind: GalleryKind): List<GalleryPhoto> {
    val (avatars, scenes) = galleryPhotos.partition { it.name.startsWith("gallery_avatar_") }
    return when (kind) {
        GalleryKind.COVER -> campusPhotos + scenes
        GalleryKind.AVATAR -> avatars + campusPhotos + scenes
        GalleryKind.POST -> campusPhotos + scenes + avatars
    }
}

private fun GalleryPhoto.toUri(context: Context) = "android.resource://${context.packageName}/drawable/$name"

// Photo gallery that opens from the bottom: campus photos plus the phone's own gallery
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GallerySheet(kind: GalleryKind, onDismiss: () -> Unit, onPicked: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<GalleryPhoto?>(null) }
    var failed by remember { mutableStateOf(false) }
    val photos = remember(kind) { photosFor(kind) }

    val phonePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val saved = copyPhotoToApp(context, uri)
            if (saved != null) onPicked(saved) else failed = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppBackground
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.88f).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(appText("Gallery", "Galeri"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppAccent)
                    Text(
                        when (kind) {
                            GalleryKind.COVER -> appText("Choose a cover photo", "Kapak fotoğrafını seç")
                            GalleryKind.AVATAR -> appText("Choose a profile photo", "Profil fotoğrafını seç")
                            GalleryKind.POST -> appText("Choose a photo", "Bir fotoğraf seç")
                        },
                        fontSize = 13.sp, color = themed(Color(0xFF8A7F80), DarkPalette.TextMuted)
                    )
                }
                Button(
                    onClick = { selected?.let { onPicked(it.toUri(context)) } },
                    enabled = selected != null,
                    colors = ButtonDefaults.buttonColors(containerColor = AppButton, contentColor = Color.White)
                ) { Text(appText("Use", "Kullan"), fontWeight = FontWeight.Bold) }
            }
            if (failed) Text(
                appText("This photo could not be opened.", "Bu fotoğraf açılamadı."),
                color = MaterialTheme.colorScheme.error, fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (kind == GalleryKind.COVER) 2 else 3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                val ratio = if (kind == GalleryKind.COVER) 1.6f else 1f
                item {
                    Column(
                        Modifier.aspectRatio(ratio).clip(RoundedCornerShape(12.dp)).background(themed(Color(0xFFF8E3E8), DarkPalette.Chip))
                            .clickable {
                                phonePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(painterResource(R.drawable.campus_ic_image), null, tint = AppAccent, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(appText("From my phone", "Telefonumdan seç"), color = AppAccent, fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }
                items(photos, key = { it.name }) { photo ->
                    val isSelected = selected == photo
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        Modifier.aspectRatio(ratio).clip(shape).clickable { selected = photo }
                            .then(if (isSelected) Modifier.border(3.dp, AppAccent, shape) else Modifier)
                    ) {
                        Image(painterResource(photo.resId), appText("Gallery photo", "Galeri fotoğrafı"),
                            Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        if (isSelected) Box(
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(24.dp).clip(CircleShape).background(AppButton),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                    }
                }
            }
        }
    }
}
