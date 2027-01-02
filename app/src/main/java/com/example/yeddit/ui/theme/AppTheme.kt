package com.example.yeddit.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Light or dark theme of the whole app. Follows the phone until the user
// picks one in the settings.
object AppTheme {
    var isDark by mutableStateOf(false)
        private set

    fun load(context: Context, phoneIsDark: Boolean) {
        isDark = preferences(context).getBoolean(KEY_DARK, phoneIsDark)
    }

    fun setDark(context: Context, dark: Boolean) {
        preferences(context).edit().putBoolean(KEY_DARK, dark).apply()
        isDark = dark
    }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences("yeddit_theme", Context.MODE_PRIVATE)

    private const val KEY_DARK = "dark"
}
