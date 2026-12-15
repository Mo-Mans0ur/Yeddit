
package com.example.yeddit.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.util.UUID

class DemoAuthRepositoryTest {

    private val repository = DemoAuthRepository()

    // Test login with valid credentials
    @Test
    fun correctCredentialsAreAccepted() = runBlocking {

        val result = repository.login(
            "demo@std.yeditepe.edu.tr",
            "yeddit123"
        )

        assertTrue(result)
    }

    // Test login with invalid credentials
    @Test
    fun incorrectPasswordIsRejected() = runBlocking {

        val result = repository.login(
            "demo@std.yeditepe.edu.tr",
            "wrongpassword"
        )

        assertFalse(result)
    }

    // Tests login with unknown account
    @Test
    fun unknownAccountIsRejected() = runBlocking {

        val result = repository.login(
            "unknown@std.yeditepe.edu.tr",
            "test123"
        )

        assertFalse(result)
    }

    // Tests whether uppercase email addresses are accepted
    @Test
    fun uppercaseEmailIsAccepted() = runBlocking {

        val result = repository.login(
            "DEMO@STD.YEDITEPE.EDU.TR",
            "yeddit123"
        )

        assertTrue(result)
    }

    // Test registration with a new account
    @Test
    fun newAccountCanBeRegistered() = runBlocking {

        val email =
            "${UUID.randomUUID()}@std.yeditepe.edu.tr"

        val result = repository.register(
            "New Student",
            email = email,
            password = "test123"
        )

        assertTrue(result)
    }

    // Tests whether duplicate account is rejected
    @Test
    fun duplicateAccountIsRejected() = runBlocking {

        val email =
            "${UUID.randomUUID()}@std.yeditepe.edu.tr"

        val firstRegistration = repository.register(
            "Duplicate Student",
            email = email,
            password = "test123"
        )

        assertTrue(firstRegistration)

        val secondRegistration = repository.register(
            "Duplicate Student",
            email = email,
            password = "test123"
        )

        assertFalse(secondRegistration)
    }

    // Tests login with a newly registered account
    @Test
    fun registeredAccountCanLogin() = runBlocking {

        val email =
            "${UUID.randomUUID()}@std.yeditepe.edu.tr"

        val registrationResult = repository.register(
            "New Student",
            email = email,
            password = "test123"
        )

        assertTrue(registrationResult)

        val loginResult = repository.login(
            email = email,
            password = "test123"
        )

        assertTrue(loginResult)
    }

    // Tests a valid password reset request
    @Test
    fun validPasswordResetRequestIsAccepted() = runBlocking {

        val result = repository.requestPasswordReset(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertTrue(result)
    }

    // Tests password reset request for an invalid email
    @Test
    fun invalidPasswordResetRequestIsRejected() = runBlocking {

        val result = repository.requestPasswordReset(
            email = "student@gmail.com"
        )

        assertFalse(result)
    }

    // Google Sign-In tests

    // Tests Google authentication with a valid student email
    @Test
    fun validGoogleStudentEmailIsAccepted() = runBlocking {

        val result = repository.googleSignIn(
            email = "demo@std.yeditepe.edu.tr"
        )

        assertTrue(result)
    }

    // Tests Google authentication with a personal email
    @Test
    fun personalGoogleEmailIsRejected() = runBlocking {

        val result = repository.googleSignIn(
            email = "student@gmail.com"
        )

        assertFalse(result)
    }

    // Tests Google authentication with an empty email
    @Test
    fun emptyGoogleEmailIsRejected() = runBlocking {

        val result = repository.googleSignIn(
            email = ""
        )

        assertFalse(result)
    }

    // Tests Google authentication with an invalid email format
    @Test
    fun invalidGoogleEmailFormatIsRejected() = runBlocking {

        val result = repository.googleSignIn(
            email = "student"
        )

        assertFalse(result)
    }

    // Tests Google authentication with an uppercase student email
    @Test
    fun uppercaseGoogleEmailIsAccepted() = runBlocking {

        val result = repository.googleSignIn(
            email = "DEMO@STD.YEDITEPE.EDU.TR"
        )

        assertTrue(result)
    }
}
