package com.example.yeddit.auth.network

data class ChangePasswordRequest(

    val email: String,
    val currentPassword: String,
    val newPassword: String
)
