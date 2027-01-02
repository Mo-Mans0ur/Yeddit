package com.example.yeddit.ui.photos

import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
import android.content.Context
import android.content.SharedPreferences
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

// Profile and cover photos of the accounts on this phone. Saved in preferences,
// so they are still there after the app is closed. Compose reads the map, so
// every avatar on screen changes as soon as a new photo is picked.
object ProfilePhotos {
    private val photos = mutableStateMapOf<String, String>()
    private var preferences: SharedPreferences? = null

    fun initialize(context: Context) {
        if (preferences != null) return
        val prefs = context.applicationContext.getSharedPreferences("yeddit_photos", Context.MODE_PRIVATE)
        preferences = prefs
        prefs.all.forEach { (key, value) -> if (value is String) photos[key] = value }
    }

    fun avatar(userId: String): String? = photos["avatar_$userId"]
    fun cover(userId: String): String? = photos["cover_$userId"]
    fun setAvatar(userId: String, uri: String?) = save("avatar_$userId", uri)
    fun setCover(userId: String, uri: String?) = save("cover_$userId", uri)

    private fun save(key: String, uri: String?) {
        if (uri == null) photos.remove(key) else photos[key] = uri
        preferences?.edit()?.putString(key, uri)?.apply()
    }
}

// Copies a photo picked from the phone into the app, so it keeps working later
suspend fun copyPhotoToApp(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        val folder = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(folder, UUID.randomUUID().toString())
        val copied = context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        if (copied == null) null else Uri.fromFile(file).toString()
    }.getOrNull()
}

private fun decodePhoto(context: Context, uri: String): ImageBitmap? = runCatching {
    val source = ImageDecoder.createSource(context.contentResolver, Uri.parse(uri))
    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        val longest = maxOf(info.size.width, info.size.height)
        if (longest > 1500) decoder.setTargetSampleSize((longest + 1499) / 1500)
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
    }.asImageBitmap()
}.getOrNull()

// Shows a photo from the gallery, the phone or the app's own files
@Composable
fun UriImage(
    uri: String,
    description: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) { decodePhoto(context, uri) }
    }
    val image = bitmap
    if (image != null) Image(image, description, modifier, contentScale = contentScale)
    else Box(modifier.background(themed(Color(0xFFF2E9E9), DarkPalette.SurfaceRaised)))
}
