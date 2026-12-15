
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

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository =
        RemoteAuthRepository()
) : ViewModel() {

    // Holds the current password recovery state
    private val _uiState =
        MutableStateFlow(ForgotPasswordUiState())

    // Exposes the state as a read-only StateFlow
    val uiState: StateFlow<ForgotPasswordUiState> =
        _uiState.asStateFlow()

    // Updates the email in the UI state
    fun updateEmail(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                errorMessage = null,
                isResetRequested = false
            )
        }
    }

    // Handles password reset requests
    fun requestPasswordReset() {

        val currentState = _uiState.value

        // Prevents duplicate requests
        if (currentState.isLoading ||
            currentState.isResetRequested
        ) {
            return
        }

        // Validates the email input
        val validationError = AuthValidator.validateEmail(
            currentState.email
        )

        // Stops the request if validation fails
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

        // Performs the password reset request
        viewModelScope.launch {
            try {

                val success = authRepository.requestPasswordReset(
                    email = currentState.email.trim()
                )

                // Updates the password reset result
                _uiState.update {
                    it.copy(
                        isResetRequested = success,
                        errorMessage = if (success) {
                            null
                        } else {
                            "Failed to send password reset email. Please try again."
                        }
                    )
                }

            } catch (exception: CancellationException) {

                // Allows coroutine cancellation
                throw exception

            } catch (exception: IOException) {

                // Handles network connection errors
                Log.e(
                    "YedditAuth",
                    "Password reset network request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "Unable to connect to the server. Please try again."
                    )
                }

            } catch (exception: Exception) {

                // Handles unexpected errors
                Log.e(
                    "YedditAuth",
                    "Password reset request failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        errorMessage = "An unexpected error occurred. Please try again."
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
