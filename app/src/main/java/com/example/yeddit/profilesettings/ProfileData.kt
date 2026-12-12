package com.example.yeddit.profilesettings

data class ProfileData(
    val userId: Int,
    val fullName: String,
    val email: String,
    val department: String = "",
    val classInfo: String = "",
    val bio: String = "",
    val isPrivate: Boolean = false
) {
    // "demo@std.yeditepe.edu.tr" -> "demo"
    val username: String get() = email.substringBefore("@")
}