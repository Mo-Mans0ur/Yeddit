
package com.example.yeddit.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yeddit.auth.network.RemoteAuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class RegisterViewModel(
    private val authRepository: AuthRepository =
        RemoteAuthRepository()
) : ViewModel() {

    // Holds the current state of the registration UI
    private val _uiState = MutableStateFlow(RegisterUiState())

    // Exposes the state as a read-only StateFlow
    val uiState: StateFlow<RegisterUiState> =
        _uiState.asStateFlow()

    // Updates the full name
    fun updateFullName(fullName: String) {
        _uiState.update {
            it.copy(
                fullName = fullName,
                errorMessage = null
            )
        }
    }

    // Updates the email
    fun updateEmail(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                errorMessage = null
            )
        }
    }

    // Updates the password
    fun updatePassword(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                errorMessage = null
            )
        }
    }

    // Toggles password visibility
    fun togglePasswordVisibility() {
        _uiState.update {
            it.copy(
                isPasswordVisible = !it.isPasswordVisible
            )
        }
    }

    // Handles regular account registration
    fun register() {

        val currentState = _uiState.value

        // Prevents multiple authentication attempts
        if (
            currentState.isLoading ||
            currentState.isRegistered ||
            currentState.isGoogleAuthenticated
        ) {
            return
        }

        // Validates the registration fields
        val validationError = AuthValidator.validateRegister(
            fullName = currentState.fullName,
            email = currentState.email,
            password = currentState.password
        )

        if (validationError != null) {
            _uiState.update {
                it.copy(
                    errorMessage = validationError
                )
            }

            return
        }

        // Starts the loading state
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        // Performs regular registration
        viewModelScope.launch {
            try {
                val success = authRepository.register(
                    fullName = currentState.fullName.trim(),
                    email = currentState.email.trim(),
                    password = currentState.password
                )

                // Updates the regular registration result
                _uiState.update {
                    it.copy(
                        isRegistered = success,
                        isGoogleAuthenticated = false,
                        password = if (success) "" else it.password,
                        isPasswordVisible = false,
                        errorMessage = if (success) {
                            null
                        } else {
                            "Registration failed. Please check your details and try again."
                        }
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: IOException) {

                // Handles network connection errors
                Log.e(
                    "YedditAuth",
                    "Registration network request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to connect to the server. Please try again."
                    )
                }

            } catch (exception: Exception) {

                // Handles unexpected registration errors
                Log.e(
                    "YedditAuth",
                    "Registration request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "An unexpected error occurred. Please try again later."
                    )
                }

            } finally {

                // Resets the loading state
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    // Handles simulated Google authentication
    fun registerWithGoogle(email: String) {

        val currentState = _uiState.value

        // Prevents multiple authentication attempts
        if (
            currentState.isLoading ||
            currentState.isRegistered ||
            currentState.isGoogleAuthenticated
        ) {
            return
        }

        // Validates the selected Google email
        val validationError = AuthValidator.validateEmail(email)

        if (validationError != null) {
            _uiState.update {
                it.copy(
                    errorMessage = validationError
                )
            }

            return
        }

        // Starts the loading state
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        // Performs Google authentication
        viewModelScope.launch {
            try {
                val success = authRepository.googleSignIn(
                    email = email.trim()
                )

                // Updates the Google authentication result
                _uiState.update {
                    it.copy(
                        isRegistered = false,
                        isGoogleAuthenticated = success,
                        email = if (success) email.trim() else it.email,
                        password = if (success) "" else it.password,
                        isPasswordVisible = false,
                        errorMessage = if (success) {
                            null
                        } else {
                            "Google Sign-In failed"
                        }
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: IOException) {

                // Handles network connection errors
                Log.e(
                    "YedditAuth",
                    "Google registration network request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to connect to the server. Please try again."
                    )
                }

            } catch (exception: Exception) {

                // Handles unexpected Google authentication errors
                Log.e(
                    "YedditAuth",
                    "Google registration request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to continue with Google. Please try again later."
                    )
                }

            } finally {

                // Resets the loading state
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }
}
