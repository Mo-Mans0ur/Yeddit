package com.example.yeddit.profilesettings

import android.content.Context
import com.example.yeddit.auth.network.AuthUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalProfileRepository(context: Context) : ProfileRepository {

    // Separate file from the session prefs, so logout does not erase profiles
    private val preferences = context.applicationContext
        .getSharedPreferences("yeddit_profile", Context.MODE_PRIVATE)

    override suspend fun getProfile(user: AuthUser): ProfileData =
        withContext(Dispatchers.IO) {
            val key = "user_${user.id}"
            ProfileData(
                userId = user.id,
                fullName = preferences.getString("${key}_name", null) ?: user.fullName,
                email = user.email,
                department = preferences.getString("${key}_department", "") ?: "",
                classInfo = preferences.getString("${key}_class", "") ?: "",
                bio = preferences.getString("${key}_bio", "") ?: "",
                isPrivate = preferences.getBoolean("${key}_private", false)
            )
        }

    override suspend fun saveProfile(profile: ProfileData) {
        withContext(Dispatchers.IO) {
            val key = "user_${profile.userId}"
            preferences.edit()
                .putString("${key}_name", profile.fullName)
                .putString("${key}_department", profile.department)
                .putString("${key}_class", profile.classInfo)
                .putString("${key}_bio", profile.bio)
                .putBoolean("${key}_private", profile.isPrivate)
                .apply()
        }
    }
}