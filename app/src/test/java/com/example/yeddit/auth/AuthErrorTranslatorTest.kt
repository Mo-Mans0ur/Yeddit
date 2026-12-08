package com.example.yeddit.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorTranslatorTest {

    @Test
    fun `English messages remain unchanged`() {

        val message = "Email is required"

        val result = AuthErrorTranslator.translate(
            message = message,
            language = AuthLanguage.EN
        )

        assertEquals(message, result)
    }

    @Test
    fun `required full name is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Full name is required",
            language = AuthLanguage.TR
        )

        assertEquals("Ad soyad zorunludur.", result)
    }

    @Test
    fun `required email is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Email is required",
            language = AuthLanguage.TR
        )

        assertEquals(
            "E-posta adresi zorunludur.",
            result
        )
    }

    @Test
    fun `invalid email is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Invalid email address",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Geçersiz e-posta adresi.",
            result
        )
    }

    @Test
    fun `student email restriction is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Please use your Yeditepe student email",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Lütfen Yeditepe öğrenci e-posta adresinizi kullanın.",
            result
        )
    }

    @Test
    fun `required password is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Password is required",
            language = AuthLanguage.TR
        )

        assertEquals("Şifre zorunludur.", result)
    }

    @Test
    fun `invalid login credentials are translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Invalid email or password",
            language = AuthLanguage.TR
        )

        assertEquals(
            "E-posta adresi veya şifre hatalı.",
            result
        )
    }

    @Test
    fun `unexpected login failure is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Unable to log in. Please try again later.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Giriş yapılamadı. Lütfen daha sonra tekrar deneyin.",
            result
        )
    }

    @Test
    fun `registration failure is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Registration failed. Please check your details and try again.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Kayıt başarısız oldu. Lütfen bilgilerinizi kontrol edip tekrar deneyin.",
            result
        )
    }

    @Test
    fun `Google sign in failure is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Google Sign-In failed",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Google ile giriş başarısız oldu.",
            result
        )
    }

    @Test
    fun `unexpected Google login error is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Unable to log in with Google. Please try again later.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Google ile giriş yapılamadı. Lütfen daha sonra tekrar deneyin.",
            result
        )
    }

    @Test
    fun `unexpected Google registration error is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Unable to continue with Google. Please try again later.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Google ile devam edilemedi. Lütfen daha sonra tekrar deneyin.",
            result
        )
    }

    @Test
    fun `password reset failure is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Failed to send password reset email. Please try again.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Şifre sıfırlama e-postası gönderilemedi. Lütfen tekrar deneyin.",
            result
        )
    }

    @Test
    fun `network error is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "Unable to connect to the server. Please try again.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Sunucuya bağlanılamadı. Lütfen tekrar deneyin.",
            result
        )
    }

    @Test
    fun `unexpected error with later is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "An unexpected error occurred. Please try again later.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyin.",
            result
        )
    }

    @Test
    fun `unexpected error is translated to Turkish`() {

        val result = AuthErrorTranslator.translate(
            message = "An unexpected error occurred. Please try again.",
            language = AuthLanguage.TR
        )

        assertEquals(
            "Beklenmeyen bir hata oluştu. Lütfen tekrar deneyin.",
            result
        )
    }

    @Test
    fun `unknown messages remain unchanged`() {

        val message = "Unknown authentication error"

        val result = AuthErrorTranslator.translate(
            message = message,
            language = AuthLanguage.TR
        )

        assertEquals(message, result)
    }

    @Test
    fun `empty messages remain unchanged`() {

        val result = AuthErrorTranslator.translate(
            message = "",
            language = AuthLanguage.TR
        )

        assertEquals("", result)
    }
}