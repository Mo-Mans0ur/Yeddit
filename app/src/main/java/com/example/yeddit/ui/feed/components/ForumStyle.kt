package com.example.yeddit.ui.feed.components

import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.R
import com.example.yeddit.data.model.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Figma background (#E6DCDB), same as the campus screens
internal val ForumBg = Color(0xFFE6DCDB)
internal val ForumWine = Color(0xFF711D2B)
internal val ForumRose = Color(0xFFC69B9B)
internal val ForumInk = Color(0xFF292526)
internal val ForumMuted = Color(0xFF817878)
internal val ForumWhite = Color.White

@Composable
internal fun ForumTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(primary = ForumWine, onPrimary = Color.White,
        background = ForumBg, onBackground = ForumInk, surface = Color.White, onSurface = ForumInk,
        surfaceVariant = Color(0xFFF2E9E9), onSurfaceVariant = ForumMuted, secondary = ForumWine), content = content)
}
@Composable
internal fun ForumIcon(id: Int, description: String?, modifier: Modifier = Modifier, tint: Color = ForumWine) {
    Icon(painterResource(id), contentDescription = description, modifier = modifier.size(21.dp), tint = tint)
}
@Composable
internal fun ForumAvatar(name: String, modifier: Modifier = Modifier) {
    val photo = when (name) {
        "Ahmet Faruk Aydın" -> R.drawable.yeddit_avatar_ahmet
        "Elif Yılmaz", "Sen" -> R.drawable.yeddit_avatar_elif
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
        else -> null
    }
    val initials = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase()
    Box(modifier.size(40.dp).clip(CircleShape).background(ForumWine), contentAlignment = Alignment.Center) {
        if (photo != null) Image(painterResource(photo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else if (clubIcon != null) ForumIcon(clubIcon, null, tint = Color.White)
        else Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
@Composable
internal fun ForumPhoto(post: Post, modifier: Modifier = Modifier) {
    if (post.demoImageRes != null) {
        Image(painterResource(post.demoImageRes), "Gönderi fotoğrafı", modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
    } else if (post.demoPhoto) {
        Image(painterResource(if (post.id == "demo-walk") R.drawable.yeddit_demo_walk else R.drawable.yeddit_demo_campus), "Kampüs fotoğrafı", modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
    } else if (post.imageUri != null) {
        val context = LocalContext.current
        val bitmap by produceState<android.graphics.Bitmap?>(null, post.imageUri) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(post.imageUri)
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1500) sample *= 2
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
                }.getOrNull()
            }
        }
        val image = bitmap
        if (image != null) Image(image.asImageBitmap(), "Gönderi görseli", modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
        else Box(modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) { Text("Görsel yükleniyor veya erişilemiyor", color = ForumMuted) }
    }
}

@Composable
internal fun ForumBackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Image(painterResource(R.drawable.yeddit_new_back), "Geri dön", Modifier.size(30.dp))
    }
}
@Composable
internal fun ForumLogo(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.yeddit_demo_logo), "Yeddit", modifier.size(40.dp), contentScale = ContentScale.Fit)
}
