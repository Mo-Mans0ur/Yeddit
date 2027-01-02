package com.example.yeddit.auth.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService { // interface defines the API contract that Retrofit implements

    // Send login credentials to Mockoon
    @POST("/auth/login") // Defines the HTTP method and endpoint
    suspend fun login( // suspend supports asynchronous operations using coroutines
        @Body request: LoginRequest // Sends the request object as JSON
    ): Response<AuthResponse> // Gives us access to HTTP status and response body

    // Register a new student account
    @POST("/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    // Request a password reset
    @POST("/auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Response<AuthResponse>

    // Change the password of a signed-in student
    @POST("/auth/change-password")
    suspend fun changePassword(
        @Body request: ChangePasswordRequest
    ): Response<AuthResponse>

    // Sign in with Google
    @POST("/auth/google")
    suspend fun googleSignIn(
        @Body request: GoogleSignInRequest
    ): Response<AuthResponse>
}