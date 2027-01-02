package com.example.yeddit.profilesettings

import com.example.yeddit.AppSoftAccent
import com.example.yeddit.AppButton
import com.example.yeddit.ui.photos.UriImage
import com.example.yeddit.ui.photos.GallerySheet
import com.example.yeddit.ui.photos.GalleryKind
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent

@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit = {},
    photoUri: String? = null,
    onPhotoChanged: (String?) -> Unit = {},
    onChangeNameClick: () -> Unit = {},
    onDepartmentClick: () -> Unit = {},
    onBiographyClick: () -> Unit = {},
    onBackgroundClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showGallery by rememberSaveable { mutableStateOf(false) }
    val onChangePhotoClick = { showGallery = true }
    if (showGallery) GallerySheet(GalleryKind.AVATAR, onDismiss = { showGallery = false }) { picked ->
        onPhotoChanged(picked)
        showGallery = false
    }

    EditScaffold(onBackClick, modifier) {
        EditScreenTitle(appText("Edit Profile", "Profili Düzenle"))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clickable(onClick = onChangePhotoClick)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(AppSoftAccent),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) UriImage(photoUri, appText("Profile picture", "Profil fotoğrafı"), Modifier.fillMaxSize())
                    else Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = appText("Profile picture", "Profil fotoğrafı"),
                        tint = AppAccent,
                        modifier = Modifier.size(64.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppButton),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = appText("Change profile photo", "Profil fotoğrafını değiştir"),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = appText("Change Profile Photo", "Profil Fotoğrafını Değiştir"),
                color = AppAccent,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .clickable(onClick = onChangePhotoClick)
                    .padding(8.dp)
            )

            if (photoUri != null) Text(
                text = appText("Remove photo", "Fotoğrafı kaldır"),
                color = EditMutedText,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.clickable { onPhotoChanged(null) }.padding(8.dp)
            )

            Spacer(Modifier.height(24.dp))
            EditProfileRow(Icons.Outlined.Person, appText("Change Name", "İsim Değiştir"), onChangeNameClick)
            Spacer(Modifier.height(16.dp))
            EditProfileRow(Icons.Outlined.AccountBox, appText("Department / Class Info", "Bölüm / Sınıf Bilgisi"), onDepartmentClick)
            Spacer(Modifier.height(16.dp))
            EditProfileRow(Icons.Outlined.Create, appText("Add Biography", "Biyografi Ekle"), onBiographyClick)
            Spacer(Modifier.height(16.dp))
            EditProfileRow(Icons.Outlined.Star, appText("Change Background", "Arka Planı Değiştir"), onBackgroundClick)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun EditProfileScreenPreview() {
    MaterialTheme { EditProfileScreen() }
}