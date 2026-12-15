
package com.example.yeddit.auth.session

import com.example.yeddit.auth.network.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager {

    // Persistent session storage
    private var sessionStorage: SessionStorage? = null

    // Holds the currently authenticated user
    private val _currentUser =
        MutableStateFlow<AuthUser?>(null)

    // Exposes the current user as a read-only StateFlow
    val currentUser: StateFlow<AuthUser?> =
        _currentUser.asStateFlow()

    // Checks whether a user is currently authenticated
    val isLoggedIn: Boolean
        get() = _currentUser.value != null

    // Initializes persistent storage and restores the saved user
    fun initialize(storage: SessionStorage) {

        if (sessionStorage != null) {
            return
        }

        sessionStorage = storage

        _currentUser.value = storage.loadUser()
    }

    // Creates and saves a session after authentication
    fun createSession(user: AuthUser) {

        sessionStorage?.saveUser(user)

        _currentUser.value = user
    }

    // Retrieves the currently authenticated user
    fun getUser(): AuthUser? {

        return _currentUser.value
    }

    // Clears both the active and saved session
    fun clearSession() {

        sessionStorage?.clearUser()

        _currentUser.value = null
    }

    companion object {

        // Shared session instance for the application
        val instance: SessionManager by lazy {

            SessionManager()
        }
    }
}
