package com.example.yeddit.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
fun currentAppLanguage(): AuthLanguage {
    val context = LocalContext.current

    val storage = remember(context) { AuthLanguageStorage(context) }
    val language =
        remember(storage) { androidx.compose.runtime.mutableStateOf(storage.loadLanguage()) }
    androidx.compose.runtime.DisposableEffect(storage) {
        val unsubscribe = storage.observeLanguage { language.value = it }; language.value =
        storage.loadLanguage(); onDispose { unsubscribe() }
    }
    return language.value
}

@Composable
fun appText(
    english: String,
    turkish: String
): String {
    return if (currentAppLanguage() == AuthLanguage.EN) {
        english
    } else {
        turkish
    }
}