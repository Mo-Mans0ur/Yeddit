
package com.example.yeddit.auth

import com.example.yeddit.auth.network.ChangePasswordRequest
import com.example.yeddit.auth.network.AuthApiService
import com.example.yeddit.auth.network.AuthResponse
import com.example.yeddit.auth.network.AuthUser
import com.example.yeddit.auth.network.ForgotPasswordRequest
import com.example.yeddit.auth.network.GoogleSignInRequest
import com.example.yeddit.auth.network.LoginRequest
import com.example.yeddit.auth.network.RegisterRequest
import com.example.yeddit.auth.network.RemoteAuthRepository
import com.example.yeddit.auth.session.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class RemoteAuthRepositoryTest {

    // Fake API service used instead of RetrofitClient
    private class FakeAuthApiService : AuthApiService {

        // Simulated authenticated user
        val demoUser = AuthUser(
            id = 1,
            fullName = "Demo Student",
            email = "demo@std.yeditepe.edu.tr"
        )

        // Default successful API response
        var response: Response<AuthResponse> =
            Response.success(
                AuthResponse(
                    success = true,
                    message = "Success",
                    user = demoUser
                )
            )

        // Optional exception for testing network failures
        var networkException: IOException? = null

        // Stores requests received from the repository
        var lastLoginRequest: LoginRequest? = null
        var lastRegisterRequest: RegisterRequest? = null
        var lastForgotPasswordRequest: ForgotPasswordRequest? = null
        var lastGoogleSignInRequest: GoogleSignInRequest? = null

        // Returns the configured response or throws an exception
        private fun getApiResponse(): Response<AuthResponse> {

            networkException?.let {
                throw it
            }

            return response
        }

        override suspend fun login(
            request: LoginRequest
        ): Response<AuthResponse> {

            lastLoginRequest = request

            return getApiResponse()
        }

        override suspend fun changePassword(
            request: ChangePasswordRequest
        ): Response<AuthResponse> = getApiResponse()

        override suspend fun register(
            request: RegisterRequest
        ): Response<AuthResponse> {

            lastRegisterRequest = request

            return getApiResponse()
        }

        override suspend fun forgotPassword(
            request: ForgotPasswordRequest
        ): Response<AuthResponse> {

            lastForgotPasswordRequest = request

            return getApiResponse()
        }

        override suspend fun googleSignIn(
            request: GoogleSignInRequest
        ): Response<AuthResponse> {

            lastGoogleSignInRequest = request

            return getApiResponse()
        }
    }

    // Creates an independent fake API for each test
    private val fakeApiService = FakeAuthApiService()

    // Creates an independent session for each test
    private val sessionManager = SessionManager()

    // Injects the fake API and isolated session manager
    private val repository = RemoteAuthRepository(
        authApiService = fakeApiService,
        sessionManager = sessionManager
    )

    // Creates an unsuccessful HTTP response
    private fun createErrorResponse(
        statusCode: Int
    ): Response<AuthResponse> {

        return Response.error(
            statusCode,
            ResponseBody.create(
                null,
                """{"success":false,"message":"Request failed"}"""
            )
        )
    }

    // Tests successful login
    @Test
    fun successfulLoginReturnsTrue() = runBlocking {

        val result = repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "yeddit123"
        )

        assertTrue(result)
    }

    // Tests login with invalid credentials
    @Test
    fun invalidCredentialsReturnFalse() = runBlocking {

        fakeApiService.response = createErrorResponse(401)

        val result = repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "wrongpassword"
        )

        assertFalse(result)
    }

    // Tests successful registration
    @Test
    fun successfulRegistrationReturnsTrue() = runBlocking {

        fakeApiService.response = Response.success(
            201,
            AuthResponse(
                success = true,
                message = "Account created"
            )
        )

        val result = repository.register(
            fullName = "Test Student",
            email = "test@std.yeditepe.edu.tr",
            password = "test123"
        )

        assertTrue(result)
    }

    // Tests duplicate account rejection
    @Test
    fun duplicateRegistrationReturnsFalse() = runBlocking {

        fakeApiService.response = createErrorResponse(409)

        val result = repository.register(
            fullName = "Demo Student",
            email = "demo@std.yeditepe.edu.tr",
            password = "yeddit123"
        )

        assertFalse(result)
    }

    // Tests successful password reset
    @Test
    fun successfulPasswordResetReturnsTrue() = runBlocking {

        fakeApiService.response = Response.success(
            AuthResponse(
                success = true,
                message = "Password reset requested"
            )
        )

        val result = repository.requestPasswordReset(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertTrue(result)
    }

    // Tests a rejected password reset
    @Test
    fun rejectedPasswordResetReturnsFalse() = runBlocking {

        fakeApiService.response = createErrorResponse(400)

        val result = repository.requestPasswordReset(
            email = ""
        )

        assertFalse(result)
    }

    // Tests successful Google authentication
    @Test
    fun successfulGoogleSignInReturnsTrue() = runBlocking {

        val result = repository.googleSignIn(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertTrue(result)
    }

    // Tests rejected Google authentication
    @Test
    fun rejectedGoogleSignInReturnsFalse() = runBlocking {

        fakeApiService.response = createErrorResponse(403)

        val result = repository.googleSignIn(
            email = "student@gmail.com"
        )

        assertFalse(result)
    }

    // Tests HTTP 200 with success set to false
    @Test
    fun unsuccessfulResponseBodyReturnsFalse() = runBlocking {

        fakeApiService.response = Response.success(
            AuthResponse(
                success = false,
                message = "Authentication failed"
            )
        )

        val result = repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "yeddit123"
        )

        assertFalse(result)
    }

    // Tests a successful HTTP response with an empty body
    @Test
    fun emptyResponseBodyReturnsFalse() = runBlocking {

        fakeApiService.response =
            Response.success<AuthResponse>(null)

        val result = repository.googleSignIn(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertFalse(result)
    }

    // Tests whether login emails are trimmed
    @Test
    fun loginEmailIsTrimmed() = runBlocking {

        repository.login(
            email = "  demo@std.yeditepe.edu.tr  ",
            password = "yeddit123"
        )

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            fakeApiService.lastLoginRequest?.email
        )
    }

    // Tests whether passwords are preserved exactly
    @Test
    fun loginPasswordIsNotModified() = runBlocking {

        repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "  test123  "
        )

        assertEquals(
            "  test123  ",
            fakeApiService.lastLoginRequest?.password
        )
    }

    // Tests whether registration fields are trimmed
    @Test
    fun registrationFieldsAreTrimmed() = runBlocking {

        repository.register(
            fullName = "  Test Student  ",
            email = "  test@std.yeditepe.edu.tr  ",
            password = "  test123  "
        )

        assertEquals(
            "Test Student",
            fakeApiService.lastRegisterRequest?.fullName
        )

        assertEquals(
            "test@std.yeditepe.edu.tr",
            fakeApiService.lastRegisterRequest?.email
        )

        assertEquals(
            "  test123  ",
            fakeApiService.lastRegisterRequest?.password
        )
    }

    // Tests whether password reset emails are trimmed
    @Test
    fun passwordResetEmailIsTrimmed() = runBlocking {

        repository.requestPasswordReset(
            email = "  demo@std.yeditepe.edu.tr  "
        )

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            fakeApiService.lastForgotPasswordRequest?.email
        )
    }

    // Tests whether Google emails are trimmed
    @Test
    fun googleEmailIsTrimmed() = runBlocking {

        repository.googleSignIn(
            email = "  demo@std.yeditepe.edu.tr  "
        )

        assertEquals(
            "demo@std.yeditepe.edu.tr",
            fakeApiService.lastGoogleSignInRequest?.email
        )
    }

    // Tests whether network exceptions reach the ViewModel
    @Test
    fun networkExceptionIsPropagated() = runBlocking {

        fakeApiService.networkException =
            IOException("Connection refused")

        try {

            repository.googleSignIn(
                email = "demo@std.yeditepe.edu.tr"
            )

            fail("Expected an IOException")

        } catch (exception: IOException) {

            assertEquals(
                "Connection refused",
                exception.message
            )
        }
    }

    // SESSION MANAGEMENT TESTS

    // Tests whether successful login creates a session
    @Test
    fun successfulLoginCreatesSession() = runBlocking {

        val result = repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "yeddit123"
        )

        assertTrue(result)
        assertTrue(sessionManager.isLoggedIn)

        assertEquals(
            fakeApiService.demoUser,
            sessionManager.getUser()
        )
    }

    // Tests whether Google authentication creates a session
    @Test
    fun successfulGoogleSignInCreatesSession() = runBlocking {

        val googleUser = AuthUser(
            id = 82595,
            fullName = "Google Student",
            email = "google@std.yeditepe.edu.tr"
        )

        fakeApiService.response = Response.success(
            AuthResponse(
                success = true,
                message = "Google sign-in successful",
                user = googleUser
            )
        )

        val result = repository.googleSignIn(
            email = "google@std.yeditepe.edu.tr"
        )

        assertTrue(result)
        assertTrue(sessionManager.isLoggedIn)

        assertEquals(
            googleUser,
            sessionManager.getUser()
        )
    }

    // Tests whether failed login leaves the session empty
    @Test
    fun failedLoginDoesNotCreateSession() = runBlocking {

        fakeApiService.response = createErrorResponse(401)

        val result = repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "wrongpassword"
        )

        assertFalse(result)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.getUser())
    }

    // Tests whether rejected Google login leaves the session empty
    @Test
    fun failedGoogleSignInDoesNotCreateSession() = runBlocking {

        fakeApiService.response = createErrorResponse(403)

        val result = repository.googleSignIn(
            email = "student@gmail.com"
        )

        assertFalse(result)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.getUser())
    }

    // Tests login with a successful response but no user
    @Test
    fun loginWithoutUserReturnsFalse() = runBlocking {

        fakeApiService.response = Response.success(
            AuthResponse(
                success = true,
                message = "Login successful",
                user = null
            )
        )

        val result = repository.login(
            email = "demo@std.yeditepe.edu.tr",
            password = "yeddit123"
        )

        assertFalse(result)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.getUser())
    }

    // Tests Google login with missing user information
    @Test
    fun googleSignInWithoutUserReturnsFalse() = runBlocking {

        fakeApiService.response = Response.success(
            AuthResponse(
                success = true,
                message = "Google sign-in successful",
                user = null
            )
        )

        val result = repository.googleSignIn(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertFalse(result)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.getUser())
    }

    // Tests whether registration avoids creating a session
    @Test
    fun registrationDoesNotCreateSession() = runBlocking {

        fakeApiService.response = Response.success(
            201,
            AuthResponse(
                success = true,
                message = "Account created",
                user = fakeApiService.demoUser
            )
        )

        val result = repository.register(
            fullName = "Demo Student",
            email = "demo@std.yeditepe.edu.tr",
            password = "yeddit123"
        )

        assertTrue(result)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.getUser())
    }

    // Tests whether password recovery avoids creating a session
    @Test
    fun passwordResetDoesNotCreateSession() = runBlocking {

        fakeApiService.response = Response.success(
            AuthResponse(
                success = true,
                message = "Password reset requested",
                user = fakeApiService.demoUser
            )
        )

        val result = repository.requestPasswordReset(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertTrue(result)
        assertFalse(sessionManager.isLoggedIn)
        assertNull(sessionManager.getUser())
    }
}
