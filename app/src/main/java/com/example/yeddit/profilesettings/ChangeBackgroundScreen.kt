package com.example.yeddit.profilesettings

import com.example.yeddit.ui.photos.UriImage
import com.example.yeddit.ui.photos.GallerySheet
import com.example.yeddit.ui.photos.GalleryKind
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent

@Composable
fun ChangeBackgroundScreen(
    onBackClick: () -> Unit = {},
    currentUri: String? = null,
    onSaveClick: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selected by rememberSaveable { mutableStateOf(currentUri) }
    var showGallery by rememberSaveable { mutableStateOf(false) }
    val onChoosePhotoClick = { showGallery = true }
    if (showGallery) GallerySheet(GalleryKind.COVER, onDismiss = { showGallery = false }) { picked ->
        selected = picked
        showGallery = false
    }

    EditScaffold(onBackClick, modifier) {
        EditScreenTitle(appText("Change Background", "Arka Planı Değiştir"))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            EditSectionHeading(
                title = appText("Give your profile a new look", "Profiline yeni bir görünüm ver"),
                description = appText("Choose a photo to appear at the top of your profile and make it your own.", "Profilinin üstünde görünecek bir fotoğraf seç ve onu kendine özel yap.")
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = appText("Background photo", "Arka plan fotoğrafı"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(200.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable(onClick = onChoosePhotoClick)
                    .drawBehind {
                        drawRoundRect(
                            color = AppAccent,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                            ),
                            cornerRadius = CornerRadius(14.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val preview = selected
                if (preview != null) UriImage(preview, appText("Background photo", "Arka plan fotoğrafı"), Modifier.fillMaxSize())
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.AddCircle,
                        contentDescription = null,
                        tint = AppAccent,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = appText("No photo selected yet", "Henüz fotoğraf seçilmedi"),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = appText("JPG or PNG · Landscape photos work better", "JPG veya PNG · Yatay fotoğraflar daha iyi görünür"),
                        style = MaterialTheme.typography.labelSmall,
                        color = EditMutedText
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onChoosePhotoClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = AppAccent
                ),
                border = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp)
            ) {
                Text(appText("Choose Photo", "Fotoğraf Seç"), fontWeight = FontWeight.Bold)
            }
            if (selected != null) TextButton(
                onClick = { selected = null },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) { Text(appText("Remove photo", "Fotoğrafı kaldır"), color = EditMutedText) }
            Spacer(Modifier.height(8.dp))
            Text(
                text = appText("After selecting a photo, you can check it in the preview.", "Fotoğrafı seçtikten sonra önizlemede kontrol edebilirsin."),
                style = MaterialTheme.typography.labelSmall,
                color = EditMutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        Text(
            text = appText("Your background is visible to everyone who visits your profile.", "Arka planın profilini ziyaret eden herkese görünür."),
            style = MaterialTheme.typography.labelSmall,
            color = EditMutedText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        EditPrimaryButton(
            text = appText("Save", "Kaydet"),
            onClick = { onSaveClick(selected) },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ChangeBackgroundScreenPreview() {
    MaterialTheme { ChangeBackgroundScreen() }
}