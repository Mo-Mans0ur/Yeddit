package com.example.yeddit.auth.network

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val user: AuthUser? = null
)
