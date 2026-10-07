package com.prototype001.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototype001.app.domain.enums.UserRole
import com.prototype001.app.domain.model.ChildProfile
import com.prototype001.app.domain.model.User
import com.prototype001.app.domain.repository.ChildProfileRepository
import com.prototype001.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface QukiHomeUiState {
    data object Loading : QukiHomeUiState
    data class Success(val profile: ChildProfile) : QukiHomeUiState
}

@HiltViewModel
class QukiHomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val childProfileRepository: ChildProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<QukiHomeUiState>(QukiHomeUiState.Loading)
    val uiState: StateFlow<QukiHomeUiState> = _uiState.asStateFlow()

    init {
        loadOrInitProfile()
    }

    private fun loadOrInitProfile() {
        viewModelScope.launch {
            val defaultUserId = "user_default_child"
            var profile = childProfileRepository.getChildProfile(defaultUserId)
            if (profile == null) {
                userRepository.saveUser(
                    User(
                        userId = defaultUserId,
                        role = UserRole.CHILD,
                        displayName = "Panca"
                    )
                )
                profile = ChildProfile(
                    userId = defaultUserId,
                    displayName = "Panca",
                    avatarId = "👦",
                    level = 1,
                    xp = 0,
                    points = 0,
                    streakDays = 1
                )
                childProfileRepository.saveChildProfile(profile)
            }

            _uiState.value = QukiHomeUiState.Success(profile)

            // Observe profile for real-time gamification updates
            childProfileRepository.observeChildProfile(defaultUserId).collect { updated ->
                if (updated != null) {
                    _uiState.value = QukiHomeUiState.Success(updated)
                }
            }
        }
    }
}