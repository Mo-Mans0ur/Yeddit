package com.example.yeddit.auth

import android.content.Context

class AuthLanguageStorage(context: Context) {

    companion object {

        private const val PREFERENCES_NAME =
            "yeddit_language"

        private const val KEY_LANGUAGE =
            "selected_language"
    }

    // Stores the selected application language
    private val preferences =
        context.applicationContext.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )

    // Saves the selected language
    fun saveLanguage(language: AuthLanguage) {

        preferences.edit()
            .putString(KEY_LANGUAGE, language.name)
            .apply()
    }

    // Retrieves the previously selected language
    fun loadLanguage(): AuthLanguage {

        val savedLanguage = preferences.getString(
            KEY_LANGUAGE,
            AuthLanguage.EN.name
        )

        return AuthLanguage.entries.firstOrNull {
            it.name == savedLanguage
        } ?: AuthLanguage.EN
    }

    // Resets the saved language preference
    fun clearLanguage() {

        preferences.edit()
            .remove(KEY_LANGUAGE)
            .apply()
    }
    fun observeLanguage(onChange: (AuthLanguage) -> Unit): () -> Unit {
        val listener =
            android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY_LANGUAGE) onChange(loadLanguage())
            }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        return { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
}

