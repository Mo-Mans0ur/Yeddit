package com.example.yeddit.auth

import com.example.yeddit.auth.network.AuthApiService
import com.example.yeddit.auth.network.AuthResponse
import com.example.yeddit.auth.network.ForgotPasswordRequest
import com.example.yeddit.auth.network.GoogleSignInRequest
import com.example.yeddit.auth.network.LoginRequest
import com.example.yeddit.auth.network.RegisterRequest
import com.example.yeddit.auth.network.RemoteAuthRepository
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class RemoteAuthRepositoryTest {

    // Fake API service used instead of RetrofitClient
    private class FakeAuthApiService : AuthApiService {

        // Default successful API response
        var response: Response<AuthResponse> =
            Response.success(
                AuthResponse(
                    success = true,
                    message = "Success"
                )
            )

        // Optional exception for testing network failures
        var networkException: IOException? = null

        // Stores the requests received from the repository
        var lastLoginRequest: LoginRequest? = null
        var lastRegisterRequest: RegisterRequest? = null
        var lastForgotPasswordRequest: ForgotPasswordRequest? = null
        var lastGoogleSignInRequest: GoogleSignInRequest? = null

        // Returns the configured response or throws a network exception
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

    // Creates a fake API service for each test
    private val fakeApiService = FakeAuthApiService()

    // Injects the fake API instead of using a real network connection
    private val repository = RemoteAuthRepository(
        authApiService = fakeApiService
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

    // Tests an HTTP 200 response with success set to false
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

    // Tests whether passwords are preserved exactly as entered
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

    // Tests whether registration fields are trimmed correctly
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
}
