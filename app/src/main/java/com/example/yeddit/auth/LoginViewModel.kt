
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

class LoginViewModel(
    private val authRepository: AuthRepository =
        RemoteAuthRepository()
) : ViewModel() {

    // Holds the current UI state of the login screen
    private val _uiState = MutableStateFlow(LoginUiState())

    // Exposes the UI state as an immutable StateFlow
    val uiState: StateFlow<LoginUiState> =
        _uiState.asStateFlow()

    // Updates the email input
    fun updateEmail(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                errorMessage = null
            )
        }
    }

    // Updates the password input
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

    // Authentication using email and password
    fun login() {

        val currentState = _uiState.value

        // Prevents multiple login attempts
        if (currentState.isLoading || currentState.isLoggedIn) {
            return
        }

        // Validates the email and password inputs
        val validationError = AuthValidator.validateLogin(
            email = currentState.email,
            password = currentState.password
        )

        // Stops login if validation fails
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

        // Performs authentication using a coroutine
        viewModelScope.launch {
            try {
                val success = authRepository.login(
                    email = currentState.email.trim(),
                    password = currentState.password
                )

                // Updates the UI after the login request
                _uiState.update {
                    it.copy(
                        isLoggedIn = success,
                        password = if (success) "" else it.password,
                        isPasswordVisible = false,
                        errorMessage = if (success) {
                            null
                        } else {
                            "Invalid email or password"
                        }
                    )
                }

            } catch (exception: CancellationException) {

                // Allows the coroutine to cancel normally
                throw exception

            } catch (exception: IOException) {

                // Handles network connection errors
                Log.e(
                    "YedditAuth",
                    "Login network request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to connect to the server. Please try again."
                    )
                }

            } catch (exception: Exception) {

                // Handles other unexpected login errors
                Log.e(
                    "YedditAuth",
                    "Login request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to log in. Please try again later."
                    )
                }

            } finally {

                // Stops the loading indicator
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    // Authentication using simulated Google Sign-In
    fun googleSignIn(email: String) {

        val currentState = _uiState.value

        // Prevents multiple authentication attempts
        if (currentState.isLoading || currentState.isLoggedIn) {
            return
        }

        // Validates the selected Google email
        val validationError = AuthValidator.validateEmail(email)

        // Stops authentication if validation fails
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

                // Updates the UI after Google authentication
                _uiState.update {
                    it.copy(
                        isLoggedIn = success,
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

                // Allows the coroutine to cancel normally
                throw exception

            } catch (exception: IOException) {

                // Handles network connection errors
                Log.e(
                    "YedditAuth",
                    "Google Sign-In network request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to connect to the server. Please try again."
                    )
                }

            } catch (exception: Exception) {

                // Handles other unexpected errors
                Log.e(
                    "YedditAuth",
                    "Google Sign-In request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to log in with Google. Please try again later."
                    )
                }

            } finally {

                // Stops the loading indicator
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }
}
