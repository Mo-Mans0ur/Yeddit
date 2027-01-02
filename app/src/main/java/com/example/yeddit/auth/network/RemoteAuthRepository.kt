
package com.example.yeddit.auth.network

import java.io.IOException
import com.example.yeddit.auth.AuthRepository
import com.example.yeddit.auth.session.SessionManager

class RemoteAuthRepository(
    private val authApiService: AuthApiService =
        RetrofitClient.authApiService,

    private val sessionManager: SessionManager =
        SessionManager.instance

) : AuthRepository {

    // Authenticate a student through Mockoon
    override suspend fun login(
        email: String,
        password: String
    ): Boolean {

        val request = LoginRequest(
            email = email.trim(),
            password = password
        )

        val response = authApiService.login(request)

        val responseBody = response.body()

        // Checks whether authentication was successful
        if (
            response.isSuccessful &&
            responseBody?.success == true
        ) {

            val user = responseBody.user

            // A successful login must return a user
            if (user == null) {
                return false
            }

            // Stores the authenticated user
            sessionManager.createSession(user)

            return true
        }

        return false
    }

    // Register a new student through Mockoon
    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Boolean {

        val request = RegisterRequest(
            fullName = fullName.trim(),
            email = email.trim(),
            password = password
        )

        val response = authApiService.register(request)

        return response.isSuccessful &&
                response.body()?.success == true
    }

    // Request a simulated password reset
    override suspend fun requestPasswordReset(
        email: String
    ): Boolean {

        val request = ForgotPasswordRequest(
            email = email.trim()
        )

        val response = authApiService.forgotPassword(request)

        return response.isSuccessful &&
                response.body()?.success == true
    }

    // Returns false when the current password is wrong.
    // Any other server answer is treated as a connection problem.
    suspend fun changePassword(
        email: String,
        currentPassword: String,
        newPassword: String
    ): Boolean {

        val response = authApiService.changePassword(
            ChangePasswordRequest(
                email = email.trim(),
                currentPassword = currentPassword,
                newPassword = newPassword
            )
        )

        if (response.code() == 401) {
            return false
        }

        if (!response.isSuccessful || response.body()?.success != true) {
            throw IOException("Password was not changed: ${response.code()}")
        }

        return true
    }

    // Authenticate using simulated Google Sign-In
    override suspend fun googleSignIn(
        email: String
    ): Boolean {

        val request = GoogleSignInRequest(
            email = email.trim()
        )

        val response = authApiService.googleSignIn(request)

        val responseBody = response.body()

        // Checks whether Google authentication succeeded
        if (
            response.isSuccessful &&
            responseBody?.success == true
        ) {

            val user = responseBody.user

            // A successful login must return a user
            if (user == null) {
                return false
            }

            // Stores the authenticated Google user
            sessionManager.createSession(user)

            return true
        }

        return false
    }
}
