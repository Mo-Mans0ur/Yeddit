package com.example.yeddit.ui.feed.components

import com.example.yeddit.ui.theme.AppTheme
import com.example.yeddit.ui.theme.DarkScheme
import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import com.example.yeddit.ui.photos.UriImage
import com.example.yeddit.ui.photos.ProfilePhotos
import com.example.yeddit.auth.appText
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.BackButtonArrow
import com.example.yeddit.BackButtonRed
import com.example.yeddit.R
import com.example.yeddit.data.model.Post

// Figma background (#F7F3F2), same as the campus screens
internal val ForumBg get() = themed(Color(0xFFF7F3F2), DarkPalette.Background)
internal val ForumWine get() = themed(Color(0xFF721E2B), DarkPalette.Accent)     // texts and icons
internal val ForumButton get() = themed(Color(0xFF721E2B), DarkPalette.Button)   // filled areas with white text
internal val ForumRose get() = themed(Color(0xFFC69B9B), DarkPalette.Accent)
internal val ForumInk get() = themed(Color(0xFF161513), DarkPalette.Text)
internal val ForumMuted get() = themed(Color(0xFF665D58), DarkPalette.TextMuted)
internal val ForumLine get() = themed(Color(0xFFE0D2C8), DarkPalette.Line)
internal val ForumWhite get() = themed(Color.White, DarkPalette.Surface)

@Composable
internal fun forumButtonColors() = ButtonDefaults.buttonColors(containerColor = ForumButton, contentColor = Color.White)

@Composable
internal fun ForumTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (AppTheme.isDark) DarkScheme else lightColorScheme(primary = ForumWine, onPrimary = Color.White,
        background = ForumBg, onBackground = ForumInk, surface = Color.White, onSurface = ForumInk,
        surfaceVariant = Color(0xFFF2E9E9), onSurfaceVariant = ForumMuted, secondary = ForumWine), content = content)
}
@Composable
internal fun ForumIcon(id: Int, description: String?, modifier: Modifier = Modifier, tint: Color = ForumWine) {
    Icon(painterResource(id), contentDescription = description, modifier = modifier.size(21.dp), tint = tint)
}
@Composable
internal fun ForumAvatar(name: String, modifier: Modifier = Modifier, userId: String? = null) {
    // A photo the user picked in Edit Profile comes first
    val pickedPhoto = userId?.let { ProfilePhotos.avatar(it) }
    val photo = when (name) {
        "Ahmet Faruk Aydın" -> R.drawable.yeddit_avatar_ahmet
        "Elif Yılmaz" -> R.drawable.yeddit_avatar_elif
        "Zeynep Kaya" -> R.drawable.yeddit_avatar_zeynep
        "Ece Şahin", "Ece" -> R.drawable.yeddit_avatar_ece
        "Mert Demir" -> R.drawable.yeddit_avatar_mert
        else -> null
    }
    val clubIcon = when (name) {
        "Fotoğraf Kulübü" -> R.drawable.yeddit_ic_photo
        "Yazılım Kulübü" -> R.drawable.yeddit_ic_code
        "Sinema Kulübü" -> R.drawable.yeddit_ic_film
        "Müzik Kulübü" -> R.drawable.yeddit_ic_music
        "Girişimcilik Kulübü" -> R.drawable.yeddit_ic_bulb
        "Bilgi Güvenliği Kulübü" -> R.drawable.yeddit_ic_code
        else -> null
    }
    val initials = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase()
    Box(modifier.size(40.dp).clip(CircleShape).background(ForumButton), contentAlignment = Alignment.Center) {
        if (pickedPhoto != null) UriImage(pickedPhoto, null, Modifier.fillMaxSize())
        else if (photo != null) Image(painterResource(photo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else if (clubIcon != null) ForumIcon(clubIcon, null, tint = Color.White)
        else Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
@Composable
internal fun ForumPhoto(post: Post, modifier: Modifier = Modifier) {
    if (post.demoImageRes != null) {
        Image(painterResource(post.demoImageRes), appText("Post photo", "Gönderi fotoğrafı"), modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
    } else if (post.demoPhoto) {
        Image(painterResource(if (post.id == "demo-walk") R.drawable.yeddit_demo_walk else R.drawable.yeddit_demo_campus), appText("Campus photo", "Kampüs fotoğrafı"), modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
    } else if (post.imageUri != null) {
        UriImage(post.imageUri, appText("Post photo", "Gönderi fotoğrafı"), modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)))
    }
}

@Composable
internal fun ForumBackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(BackButtonRed), contentAlignment = Alignment.Center) {
            ForumIcon(R.drawable.yeddit_ic_back, appText("Go back", "Geri dön"), tint = BackButtonArrow)
        }
    }
}
@Composable
internal fun ForumLogo(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.yeddit_demo_logo), "Yeddit", modifier.size(40.dp), contentScale = ContentScale.Fit)
}
