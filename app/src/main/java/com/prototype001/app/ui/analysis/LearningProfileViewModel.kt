package com.prototype001.app.ui.analysis

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototype001.app.data.repository.OfflinePrototypeRepository
import com.prototype001.app.domain.model.LearningResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LearningProfileUiState {
    object Loading : LearningProfileUiState
    data class Success(val result: LearningResult) : LearningProfileUiState
    data class Error(val message: String) : LearningProfileUiState
}

@HiltViewModel
class LearningProfileViewModel @Inject constructor(
    private val repository: OfflinePrototypeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val attemptId: String = checkNotNull(savedStateHandle["attemptId"])

    private val _uiState = MutableStateFlow<LearningProfileUiState>(LearningProfileUiState.Loading)
    val uiState: StateFlow<LearningProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val result = repository.getLearningResult(attemptId)
            if (result != null) {
                _uiState.value = LearningProfileUiState.Success(result)
            } else {
                _uiState.value = LearningProfileUiState.Error("Profil belajar belum tersedia.")
            }
        }
    }
}