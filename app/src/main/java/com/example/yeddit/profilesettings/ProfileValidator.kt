package com.example.yeddit.profilesettings

object ProfileValidator {

    const val MAX_NAME_LENGTH = 50
    const val MAX_BIO_LENGTH = 150

    // Returns an error message, or null when the input is valid
    fun validateName(name: String): String? = when {
        name.isBlank() -> "Name cannot be empty"
        name.trim().length < 2 -> "Name must be at least 2 characters"
        name.trim().length > MAX_NAME_LENGTH -> "Name must be at most $MAX_NAME_LENGTH characters"
        else -> null
    }

    fun validateBio(bio: String): String? =
        if (bio.length > MAX_BIO_LENGTH) {
            "Biography must be at most $MAX_BIO_LENGTH characters"
        } else null

    fun validateDepartmentAndClass(classInfo: String, department: String): String? = when {
        classInfo.isBlank() -> "Class info cannot be empty"
        department.isBlank() -> "Department cannot be empty"
        else -> null
    }
}