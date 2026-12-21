package com.example.yeddit.campus.info

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yeddit.campus.data.CampusInfo
import com.example.yeddit.campus.data.CampusRepository
import com.example.yeddit.campus.data.DemoCampusRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CampusInfoUiState(
    val isLoading: Boolean = true,
    val info: CampusInfo? = null,
    val errorMessage: String? = null
)

class CampusInfoViewModel(
    private val repository: CampusRepository = DemoCampusRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CampusInfoUiState())
    val uiState: StateFlow<CampusInfoUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val info = repository.getCampusInfo()
                _uiState.update { it.copy(isLoading = false, info = info) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Kampüs bilgileri yüklenemedi")
                }
            }
        }
    }
}
