package com.example.yeddit.auth.network

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String
)
