package com.example.yeddit.auth

object AuthErrorTranslator {

    // Centralized Turkish translations for authentication errors
    private val turkishTranslations = mapOf(

        // Full name validation
        "Full name is required" to
                "Ad soyad zorunludur.",

        // Email validation
        "Email is required" to
                "E-posta adresi zorunludur.",

        "Invalid email address" to
                "Geçersiz e-posta adresi.",

        "Please use your Yeditepe student email" to
                "Lütfen Yeditepe öğrenci e-posta adresinizi kullanın.",

        // Password validation
        "Password is required" to
                "Şifre zorunludur.",

        // Login errors
        "Invalid email or password" to
                "E-posta adresi veya şifre hatalı.",

        "Unable to log in. Please try again later." to
                "Giriş yapılamadı. Lütfen daha sonra tekrar deneyin.",

        // Registration errors
        "Registration failed. Please check your details and try again." to
                "Kayıt başarısız oldu. Lütfen bilgilerinizi kontrol edip tekrar deneyin.",

        // Google authentication errors
        "Google Sign-In failed" to
                "Google ile giriş başarısız oldu.",

        "Unable to log in with Google. Please try again later." to
                "Google ile giriş yapılamadı. Lütfen daha sonra tekrar deneyin.",

        "Unable to continue with Google. Please try again later." to
                "Google ile devam edilemedi. Lütfen daha sonra tekrar deneyin.",

        // Password reset errors
        "Failed to send password reset email. Please try again." to
                "Şifre sıfırlama e-postası gönderilemedi. Lütfen tekrar deneyin.",

        // Network errors
        "Unable to connect to the server. Please try again." to
                "Sunucuya bağlanılamadı. Lütfen tekrar deneyin.",

        // Unexpected errors
        "An unexpected error occurred. Please try again later." to
                "Beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyin.",

        "An unexpected error occurred. Please try again." to
                "Beklenmeyen bir hata oluştu. Lütfen tekrar deneyin."
    )

    // Returns the error message in the selected language
    fun translate(
        message: String,
        language: AuthLanguage
    ): String {

        if (language == AuthLanguage.EN) {
            return message
        }

        return turkishTranslations[message] ?: message
    }
}