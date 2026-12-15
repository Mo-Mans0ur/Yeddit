
package com.example.yeddit.auth

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Fake repository used instead of the real API
    private class FakeAuthRepository : AuthRepository {

        var loginResult = true
        var googleSignInResult = true

        var loginCallCount = 0
        var googleSignInCallCount = 0

        var networkException: IOException? = null

        var pendingLogin: CompletableDeferred<Boolean>? = null

        override suspend fun login(
            email: String,
            password: String
        ): Boolean {

            loginCallCount++

            networkException?.let {
                throw it
            }

            return pendingLogin?.await() ?: loginResult
        }

        override suspend fun register(
            fullName: String,
            email: String,
            password: String
        ): Boolean {
            return true
        }

        override suspend fun requestPasswordReset(
            email: String
        ): Boolean {
            return true
        }

        override suspend fun googleSignIn(
            email: String
        ): Boolean {

            googleSignInCallCount++

            networkException?.let {
                throw it
            }

            return googleSignInResult
        }
    }

    private val repository = FakeAuthRepository()

    private val viewModel = LoginViewModel(
        authRepository = repository
    )

    // Tests the initial login UI state
    @Test
    fun initialStateIsCorrect() {

        val state = viewModel.uiState.value

        assertEquals("", state.email)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertFalse(state.isLoggedIn)
        assertFalse(state.isPasswordVisible)
        assertNull(state.errorMessage)
    }

    // Tests updating the email
    @Test
    fun emailCanBeUpdated() {

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            viewModel.uiState.value.email
        )
    }

    // Tests updating the password
    @Test
    fun passwordCanBeUpdated() {

        viewModel.updatePassword("yeddit123")

        assertEquals(
            "yeddit123",
            viewModel.uiState.value.password
        )
    }

    // Tests toggling password visibility
    @Test
    fun passwordVisibilityCanBeToggled() {

        assertFalse(
            viewModel.uiState.value.isPasswordVisible
        )

        viewModel.togglePasswordVisibility()

        assertTrue(
            viewModel.uiState.value.isPasswordVisible
        )

        viewModel.togglePasswordVisibility()

        assertFalse(
            viewModel.uiState.value.isPasswordVisible
        )
    }

    // Tests successful login
    @Test
    fun successfulLoginUpdatesUiState() = runTest {

        repository.loginResult = true

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.updatePassword("yeddit123")

        viewModel.login()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.isLoggedIn)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("", state.password)
    }

    // Tests login with incorrect credentials
    @Test
    fun incorrectCredentialsDisplayError() = runTest {

        repository.loginResult = false

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.updatePassword("wrongpassword")

        viewModel.login()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoggedIn)
        assertFalse(state.isLoading)

        assertEquals(
            "Invalid email or password",
            state.errorMessage
        )
    }

    // Tests whether an empty email prevents login
    @Test
    fun emptyEmailPreventsLogin() = runTest {

        viewModel.updatePassword("yeddit123")

        viewModel.login()

        advanceUntilIdle()

        assertEquals(
            "Email is required",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(0, repository.loginCallCount)
    }

    // Tests whether a personal email prevents login
    @Test
    fun personalEmailPreventsLogin() = runTest {

        viewModel.updateEmail("student@gmail.com")
        viewModel.updatePassword("yeddit123")

        viewModel.login()

        advanceUntilIdle()

        assertEquals(
            "Please use your Yeditepe student email",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(0, repository.loginCallCount)
    }

    // Tests successful Google authentication
    @Test
    fun successfulGoogleSignInUpdatesUiState() = runTest {

        repository.googleSignInResult = true

        viewModel.googleSignIn(
            "demo@std.yeditepe.edu.tr"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.isLoggedIn)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            state.email
        )
    }

    // Tests whether personal Google accounts are rejected
    @Test
    fun personalGoogleAccountIsRejected() = runTest {

        viewModel.googleSignIn(
            "student@gmail.com"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoggedIn)

        assertEquals(
            "Please use your Yeditepe student email",
            state.errorMessage
        )

        assertEquals(
            0,
            repository.googleSignInCallCount
        )
    }

    // Tests rejected Google authentication
    @Test
    fun failedGoogleSignInDisplaysError() = runTest {

        repository.googleSignInResult = false

        viewModel.googleSignIn(
            "demo@std.yeditepe.edu.tr"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoggedIn)
        assertFalse(state.isLoading)

        assertEquals(
            "Google Sign-In failed",
            state.errorMessage
        )
    }

    // Tests network failure during regular login
    @Test
    fun loginNetworkFailureDisplaysError() = runTest {

        repository.networkException =
            IOException("Connection refused")

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.updatePassword("yeddit123")

        viewModel.login()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoggedIn)
        assertFalse(state.isLoading)

        assertEquals(
            "Unable to connect to the server. Please try again.",
            state.errorMessage
        )
    }

    // Tests network failure during Google Sign-In
    @Test
    fun googleNetworkFailureDisplaysError() = runTest {

        repository.networkException =
            IOException("Connection refused")

        viewModel.googleSignIn(
            "demo@std.yeditepe.edu.tr"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoggedIn)
        assertFalse(state.isLoading)

        assertEquals(
            "Unable to connect to the server. Please try again.",
            state.errorMessage
        )
    }

    // Tests whether simultaneous login attempts are prevented
    @Test
    fun multipleLoginAttemptsArePrevented() = runTest {

        val pendingLogin = CompletableDeferred<Boolean>()

        repository.pendingLogin = pendingLogin

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.updatePassword("yeddit123")

        viewModel.login()

        try {
            assertTrue(
                viewModel.uiState.value.isLoading
            )

            // Attempts another login while the first is pending
            viewModel.login()

            assertEquals(
                1,
                repository.loginCallCount
            )

        } finally {
            pendingLogin.complete(true)
            advanceUntilIdle()
        }

        assertTrue(
            viewModel.uiState.value.isLoggedIn
        )

        assertFalse(
            viewModel.uiState.value.isLoading
        )
    }

    // Tests whether updating input clears previous errors
    @Test
    fun updatingEmailClearsError() = runTest {

        viewModel.googleSignIn(
            "student@gmail.com"
        )

        advanceUntilIdle()

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        assertNull(
            viewModel.uiState.value.errorMessage
        )
    }
}
