
package com.example.yeddit.auth.session

import android.content.Context
import com.example.yeddit.auth.network.AuthUser

class SessionStorage(context: Context) {

    // Private storage for authenticated user information
    private val preferences =
        context.applicationContext.getSharedPreferences(
            "yeddit_session",
            Context.MODE_PRIVATE
        )

    // Saves the authenticated user's information
    fun saveUser(user: AuthUser) {

        preferences.edit()
            .putInt("user_id", user.id)
            .putString("full_name", user.fullName)
            .putString("email", user.email)
            .apply()
    }

    // Restores the previously saved user
    fun loadUser(): AuthUser? {

        val id = preferences.getInt("user_id", -1)

        val fullName = preferences.getString(
            "full_name",
            null
        )

        val email = preferences.getString(
            "email",
            null
        )

        // Returns null when no valid saved user exists
        if (
            id <= 0 ||
            fullName.isNullOrBlank() ||
            email.isNullOrBlank()
        ) {
            return null
        }

        return AuthUser(
            id = id,
            fullName = fullName,
            email = email
        )
    }

    // Removes saved user information during logout
    fun clearUser() {

        preferences.edit()
            .clear()
            .apply()
    }
}
