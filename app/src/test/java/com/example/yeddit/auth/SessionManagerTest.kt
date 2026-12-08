
package com.example.yeddit.auth.session

import com.example.yeddit.auth.network.AuthUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    // Creates an independent session manager for each test
    private val sessionManager = SessionManager()

    // Simulated regular student account
    private val demoUser = AuthUser(
        id = 1,
        fullName = "Demo Student",
        email = "demo@std.yeditepe.edu.tr"
    )

    // Simulated Google student account
    private val googleUser = AuthUser(
        id = 82595,
        fullName = "Google Student",
        email = "google@std.yeditepe.edu.tr"
    )

    // Tests whether the initial session is empty
    @Test
    fun initialSessionIsEmpty() {

        assertNull(sessionManager.getUser())
        assertNull(sessionManager.currentUser.value)
        assertFalse(sessionManager.isLoggedIn)
    }

    // Tests whether a session can be created
    @Test
    fun createSessionStoresUser() {

        sessionManager.createSession(demoUser)

        assertEquals(
            demoUser,
            sessionManager.getUser()
        )
    }

    // Tests whether creating a session updates login status
    @Test
    fun creatingSessionUpdatesLoginStatus() {

        sessionManager.createSession(demoUser)

        assertTrue(sessionManager.isLoggedIn)
    }

    // Tests whether StateFlow contains the authenticated user
    @Test
    fun currentUserStateFlowIsUpdated() {

        sessionManager.createSession(demoUser)

        assertEquals(
            demoUser,
            sessionManager.currentUser.value
        )
    }

    // Tests whether all user information is preserved
    @Test
    fun sessionPreservesUserInformation() {

        sessionManager.createSession(demoUser)

        val user = sessionManager.getUser()

        assertEquals(
            1,
            user?.id
        )

        assertEquals(
            "Demo Student",
            user?.fullName
        )

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            user?.email
        )
    }

    // Tests whether another user can replace the current session
    @Test
    fun newSessionReplacesPreviousUser() {

        sessionManager.createSession(demoUser)

        sessionManager.createSession(googleUser)

        assertEquals(
            googleUser,
            sessionManager.getUser()
        )

        assertTrue(sessionManager.isLoggedIn)
    }

    // Tests whether logout clears the authenticated user
    @Test
    fun clearSessionRemovesUser() {

        sessionManager.createSession(demoUser)

        sessionManager.clearSession()

        assertNull(sessionManager.getUser())
        assertNull(sessionManager.currentUser.value)
    }

    // Tests whether logout updates the login status
    @Test
    fun clearSessionUpdatesLoginStatus() {

        sessionManager.createSession(demoUser)

        sessionManager.clearSession()

        assertFalse(sessionManager.isLoggedIn)
    }

    // Tests whether clearing an empty session is safe
    @Test
    fun clearingEmptySessionIsSafe() {

        sessionManager.clearSession()

        assertNull(sessionManager.getUser())
        assertFalse(sessionManager.isLoggedIn)
    }

    // Tests whether repeated logout requests are safe
    @Test
    fun repeatedSessionClearingIsSafe() {

        sessionManager.createSession(demoUser)

        sessionManager.clearSession()
        sessionManager.clearSession()

        assertNull(sessionManager.getUser())
        assertFalse(sessionManager.isLoggedIn)
    }

    // Tests whether a user can log in again after logout
    @Test
    fun sessionCanBeRecreatedAfterLogout() {

        sessionManager.createSession(demoUser)

        sessionManager.clearSession()

        sessionManager.createSession(googleUser)

        assertTrue(sessionManager.isLoggedIn)

        assertEquals(
            googleUser,
            sessionManager.getUser()
        )
    }

    // Tests whether independent session managers
    // avoid sharing authenticated users
    @Test
    fun separateSessionManagersAreIndependent() {

        val secondSessionManager = SessionManager()

        sessionManager.createSession(demoUser)

        assertTrue(sessionManager.isLoggedIn)

        assertFalse(secondSessionManager.isLoggedIn)

        assertNull(secondSessionManager.getUser())
    }

    // Tests whether the shared instance is always the same
    @Test
    fun sharedInstanceIsConsistent() {

        val firstInstance = SessionManager.instance

        val secondInstance = SessionManager.instance

        assertSame(
            firstInstance,
            secondInstance
        )
    }
}
