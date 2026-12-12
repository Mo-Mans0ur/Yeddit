package com.example.yeddit.profilesettings

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.yeddit.auth.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: ProfileData? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saveCompleted: Boolean = false   // one-shot: the screen goes back, then consumes it
)

// @JvmOverloads lets the default viewModel() factory create it from just the Application
class ProfileViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ProfileRepository = LocalProfileRepository(application),
    private val sessionManager: SessionManager = SessionManager.instance
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val user = sessionManager.getUser() ?: return
        viewModelScope.launch {
            val profile = repository.getProfile(user)
            _uiState.update { it.copy(profile = profile) }
        }
    }

    fun updateName(newName: String) =
        save(ProfileValidator.validateName(newName)) {
            it.copy(fullName = newName.trim())
        }

    fun updateDepartmentAndClass(classInfo: String, department: String) =
        save(ProfileValidator.validateDepartmentAndClass(classInfo, department)) {
            it.copy(classInfo = classInfo.trim(), department = department.trim())
        }

    fun updateBio(bio: String) =
        save(ProfileValidator.validateBio(bio)) {
            it.copy(bio = bio.trim())
        }

    // Privacy changes stay on the same screen, so closeScreen is false
    fun updatePrivacy(isPrivate: Boolean) =
        save(null, closeScreen = false) { it.copy(isPrivate = isPrivate) }

    fun consumeSaveCompleted() {
        _uiState.update { it.copy(saveCompleted = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun save(
        validationError: String?,
        closeScreen: Boolean = true,
        change: (ProfileData) -> ProfileData
    ) {
        val current = _uiState.value.profile ?: return

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }
        if (_uiState.value.isSaving) return

        val updated = change(current)

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                repository.saveProfile(updated)
                _uiState.update {
                    it.copy(profile = updated, isSaving = false, saveCompleted = closeScreen)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("YedditProfile", "Saving profile failed", exception)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Unable to save your changes. Please try again."
                    )
                }
            }
        }
    }
}