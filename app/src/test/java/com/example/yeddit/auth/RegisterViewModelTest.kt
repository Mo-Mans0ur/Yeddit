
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
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Fake repository used instead of the real API
    private class FakeAuthRepository : AuthRepository {

        var registerResult = true
        var googleSignInResult = true

        var registerCallCount = 0
        var googleSignInCallCount = 0

        var networkException: IOException? = null

        var pendingRegistration:
                CompletableDeferred<Boolean>? = null

        override suspend fun login(
            email: String,
            password: String
        ): Boolean {
            return true
        }

        override suspend fun register(
            fullName: String,
            email: String,
            password: String
        ): Boolean {

            registerCallCount++

            networkException?.let {
                throw it
            }

            return pendingRegistration?.await()
                ?: registerResult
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

    private val viewModel = RegisterViewModel(
        authRepository = repository
    )

    // Provides valid registration credentials
    private fun enterValidCredentials() {

        viewModel.updateFullName("Test Student")

        viewModel.updateEmail(
            "student@std.yeditepe.edu.tr"
        )

        viewModel.updatePassword("test123")
    }

    // Tests the initial registration state
    @Test
    fun initialStateIsCorrect() {

        val state = viewModel.uiState.value

        assertEquals("", state.fullName)
        assertEquals("", state.email)
        assertEquals("", state.password)

        assertFalse(state.isLoading)
        assertFalse(state.isRegistered)
        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isPasswordVisible)

        assertNull(state.errorMessage)
    }

    // Tests updating the full name
    @Test
    fun fullNameCanBeUpdated() {

        viewModel.updateFullName("Test Student")

        assertEquals(
            "Test Student",
            viewModel.uiState.value.fullName
        )
    }

    // Tests updating the email
    @Test
    fun emailCanBeUpdated() {

        viewModel.updateEmail(
            "student@std.yeditepe.edu.tr"
        )

        assertEquals(
            "student@std.yeditepe.edu.tr",
            viewModel.uiState.value.email
        )
    }

    // Tests updating the password
    @Test
    fun passwordCanBeUpdated() {

        viewModel.updatePassword("test123")

        assertEquals(
            "test123",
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

    // Tests successful regular registration
    @Test
    fun successfulRegistrationUpdatesUiState() = runTest {

        repository.registerResult = true

        enterValidCredentials()

        viewModel.register()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.isRegistered)
        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isLoading)

        assertEquals("", state.password)
        assertNull(state.errorMessage)
    }

    // Tests unsuccessful regular registration
    @Test
    fun failedRegistrationDisplaysError() = runTest {

        repository.registerResult = false

        enterValidCredentials()

        viewModel.register()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isRegistered)
        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isLoading)

        assertEquals(
            "Registration failed. Please check your details and try again.",
            state.errorMessage
        )
    }

    // Tests registration without a full name
    @Test
    fun emptyFullNamePreventsRegistration() = runTest {

        enterValidCredentials()

        viewModel.updateFullName("")

        viewModel.register()

        advanceUntilIdle()

        assertEquals(
            "Full name is required",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.registerCallCount
        )
    }

    // Tests registration without an email
    @Test
    fun emptyEmailPreventsRegistration() = runTest {

        enterValidCredentials()

        viewModel.updateEmail("")

        viewModel.register()

        advanceUntilIdle()

        assertEquals(
            "Email is required",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.registerCallCount
        )
    }

    // Tests registration using a personal email
    @Test
    fun personalEmailPreventsRegistration() = runTest {

        enterValidCredentials()

        viewModel.updateEmail("student@gmail.com")

        viewModel.register()

        advanceUntilIdle()

        assertEquals(
            "Please use your Yeditepe student email",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.registerCallCount
        )
    }

    // Tests registration without a password
    @Test
    fun emptyPasswordPreventsRegistration() = runTest {

        enterValidCredentials()

        viewModel.updatePassword("")

        viewModel.register()

        advanceUntilIdle()

        assertEquals(
            "Password is required",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.registerCallCount
        )
    }

    // Tests successful Google authentication
    @Test
    fun successfulGoogleAuthenticationUpdatesUiState() = runTest {

        repository.googleSignInResult = true

        viewModel.registerWithGoogle(
            "demo@std.yeditepe.edu.tr"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.isGoogleAuthenticated)
        assertFalse(state.isRegistered)
        assertFalse(state.isLoading)

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            state.email
        )

        assertNull(state.errorMessage)
    }

    // Tests whether personal Google accounts are rejected
    @Test
    fun personalGoogleAccountIsRejected() = runTest {

        viewModel.registerWithGoogle(
            "student@gmail.com"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isRegistered)

        assertEquals(
            "Please use your Yeditepe student email",
            state.errorMessage
        )

        assertEquals(
            0,
            repository.googleSignInCallCount
        )
    }

    // Tests unsuccessful Google authentication
    @Test
    fun failedGoogleAuthenticationDisplaysError() = runTest {

        repository.googleSignInResult = false

        viewModel.registerWithGoogle(
            "demo@std.yeditepe.edu.tr"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isRegistered)
        assertFalse(state.isLoading)

        assertEquals(
            "Google Sign-In failed",
            state.errorMessage
        )
    }

    // Tests network failure during registration
    @Test
    fun registrationNetworkFailureDisplaysError() = runTest {

        repository.networkException =
            IOException("Connection refused")

        enterValidCredentials()

        viewModel.register()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isRegistered)
        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isLoading)

        assertEquals(
            "Unable to connect to the server. Please try again.",
            state.errorMessage
        )
    }

    // Tests network failure during Google authentication
    @Test
    fun googleNetworkFailureDisplaysError() = runTest {

        repository.networkException =
            IOException("Connection refused")

        viewModel.registerWithGoogle(
            "demo@std.yeditepe.edu.tr"
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isGoogleAuthenticated)
        assertFalse(state.isRegistered)
        assertFalse(state.isLoading)

        assertEquals(
            "Unable to connect to the server. Please try again.",
            state.errorMessage
        )
    }

    // Tests whether multiple registration attempts are prevented
    @Test
    fun multipleRegistrationAttemptsArePrevented() = runTest {

        val pendingRegistration =
            CompletableDeferred<Boolean>()

        repository.pendingRegistration =
            pendingRegistration

        enterValidCredentials()

        viewModel.register()

        try {

            assertTrue(
                viewModel.uiState.value.isLoading
            )

            viewModel.register()

            assertEquals(
                1,
                repository.registerCallCount
            )

        } finally {

            pendingRegistration.complete(true)

            advanceUntilIdle()
        }

        assertTrue(
            viewModel.uiState.value.isRegistered
        )

        assertFalse(
            viewModel.uiState.value.isLoading
        )
    }

    // Tests whether changing the input clears previous errors
    @Test
    fun updatingEmailClearsError() = runTest {

        viewModel.registerWithGoogle(
            "student@gmail.com"
        )

        advanceUntilIdle()

        viewModel.updateEmail(
            "student@std.yeditepe.edu.tr"
        )

        assertNull(
            viewModel.uiState.value.errorMessage
        )
    }
}
