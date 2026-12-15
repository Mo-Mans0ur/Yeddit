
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
class ForgotPasswordViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Fake repository used instead of the real API
    private class FakeAuthRepository : AuthRepository {

        var passwordResetResult = true

        var passwordResetCallCount = 0

        var networkException: IOException? = null

        var pendingPasswordReset:
                CompletableDeferred<Boolean>? = null

        var lastPasswordResetEmail: String? = null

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
            return true
        }

        override suspend fun googleSignIn(
            email: String
        ): Boolean {
            return true
        }

        override suspend fun requestPasswordReset(
            email: String
        ): Boolean {

            passwordResetCallCount++

            lastPasswordResetEmail = email

            networkException?.let {
                throw it
            }

            return pendingPasswordReset?.await()
                ?: passwordResetResult
        }
    }

    private val repository = FakeAuthRepository()

    private val viewModel = ForgotPasswordViewModel(
        authRepository = repository
    )

    // Tests the initial password recovery state
    @Test
    fun initialStateIsCorrect() {

        val state = viewModel.uiState.value

        assertEquals("", state.email)
        assertFalse(state.isLoading)
        assertFalse(state.isResetRequested)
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

    // Tests a successful password reset request
    @Test
    fun successfulPasswordResetUpdatesUiState() = runTest {

        repository.passwordResetResult = true

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.isResetRequested)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)

        assertEquals(
            1,
            repository.passwordResetCallCount
        )
    }

    // Tests whether an empty email prevents a request
    @Test
    fun emptyEmailPreventsPasswordReset() = runTest {

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        assertEquals(
            "Email is required",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.passwordResetCallCount
        )
    }

    // Tests whether an invalid email format is rejected
    @Test
    fun invalidEmailFormatIsRejected() = runTest {

        viewModel.updateEmail("student")

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        assertEquals(
            "Invalid email address",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.passwordResetCallCount
        )
    }

    // Tests whether a personal email is rejected
    @Test
    fun personalEmailIsRejected() = runTest {

        viewModel.updateEmail(
            "student@gmail.com"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        assertEquals(
            "Please use your Yeditepe student email",
            viewModel.uiState.value.errorMessage
        )

        assertEquals(
            0,
            repository.passwordResetCallCount
        )
    }

    // Tests an unsuccessful password reset request
    @Test
    fun failedPasswordResetDisplaysError() = runTest {

        repository.passwordResetResult = false

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isResetRequested)
        assertFalse(state.isLoading)

        assertEquals(
            "Failed to send password reset email. Please try again.",
            state.errorMessage
        )
    }

    // Tests network failure during password recovery
    @Test
    fun networkFailureDisplaysError() = runTest {

        repository.networkException =
            IOException("Connection refused")

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isResetRequested)
        assertFalse(state.isLoading)

        assertEquals(
            "Unable to connect to the server. Please try again.",
            state.errorMessage
        )
    }

    // Tests whether simultaneous requests are prevented
    @Test
    fun multiplePasswordResetRequestsArePrevented() = runTest {

        val pendingReset =
            CompletableDeferred<Boolean>()

        repository.pendingPasswordReset =
            pendingReset

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.requestPasswordReset()

        try {

            assertTrue(
                viewModel.uiState.value.isLoading
            )

            viewModel.requestPasswordReset()

            assertEquals(
                1,
                repository.passwordResetCallCount
            )

        } finally {

            pendingReset.complete(true)

            advanceUntilIdle()
        }

        assertTrue(
            viewModel.uiState.value.isResetRequested
        )

        assertFalse(
            viewModel.uiState.value.isLoading
        )
    }

    // Tests whether updating the email clears previous errors
    @Test
    fun updatingEmailClearsError() = runTest {

        viewModel.updateEmail(
            "student@gmail.com"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        assertNull(
            viewModel.uiState.value.errorMessage
        )
    }

    // Tests whether updating the email resets the success state
    @Test
    fun updatingEmailClearsSuccessState() = runTest {

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        assertTrue(
            viewModel.uiState.value.isResetRequested
        )

        viewModel.updateEmail(
            "another@std.yeditepe.edu.tr"
        )

        assertFalse(
            viewModel.uiState.value.isResetRequested
        )
    }

    // Tests whether repeated requests after success are prevented
    @Test
    fun repeatedSuccessfulRequestIsPrevented() = runTest {

        viewModel.updateEmail(
            "demo@std.yeditepe.edu.tr"
        )

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        viewModel.requestPasswordReset()

        advanceUntilIdle()

        assertEquals(
            1,
            repository.passwordResetCallCount
        )
    }
}
