package com.example.yeddit.auth.network

import com.example.yeddit.auth.AuthRepository

class RemoteAuthRepository(
    private val authApiService: AuthApiService =
        RetrofitClient.authApiService
) : AuthRepository {

    // Authenticate a student through Mockoon
    override suspend fun login(
        email: String,
        password: String
    ): Boolean {
        val request = LoginRequest(
            email.trim(),
            password = password
        )

        val response = authApiService.login(request)

        return response.isSuccessful &&
                response.body()?.success == true
    }

    // Register a new student through Mockoon
    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Boolean {

        val request = RegisterRequest(
            fullName.trim(),
            email.trim(),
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
            email.trim()
        )

        val response = authApiService.forgotPassword(request)

        return response.isSuccessful &&
                response.body()?.success == true
    }

    // Sign in with Google
    override suspend fun googleSignIn(
        email: String
    ): Boolean {
        val request = GoogleSignInRequest(
            email = email.trim()
        )

        val response = authApiService.googleSignIn(request)

        return response.isSuccessful &&
                response.body()?.success == true
    }
}