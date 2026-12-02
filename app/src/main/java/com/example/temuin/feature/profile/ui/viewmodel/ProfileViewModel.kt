package com.example.temuin.feature.profile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.temuin.feature.auth.data.model.User
import com.example.temuin.feature.profile.data.model.UserProfile
import com.example.temuin.feature.profile.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: UserProfile? = null,
    val error: String? = null,
    val saved: Boolean = false
)

class ProfileViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun load(
        userId: String,
        currentUser: User? = null,
        userReportsCount: Int = 0,
        userClaimsOngoingCount: Int = 0,
        userRating: Double = 0.0,
        userReviewCount: Int = 0
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.getProfile(userId) }
                .onSuccess { p ->
                    val syncedProfile = UserProfile(
                        id = currentUser?.id ?: p.id,
                        fullName = currentUser?.name?.ifBlank { p.fullName } ?: p.fullName,
                        nim = currentUser?.nim?.ifBlank { p.nim } ?: p.nim,
                        studyProgram = p.studyProgram,
                        phone = currentUser?.phone?.ifBlank { p.phone } ?: p.phone,
                        avatarUrl = p.avatarUrl,
                        itemsReported = userReportsCount,
                        claimsDone = p.claimsDone,
                        claimsOngoing = userClaimsOngoingCount,
                        rating = userRating,
                        reviewCount = userReviewCount
                    )
                    _uiState.update { it.copy(isLoading = false, profile = syncedProfile) }
                }
                .onFailure {
                    val fallbackProfile = UserProfile(
                        id = currentUser?.id ?: userId,
                        fullName = currentUser?.name ?: "Pengguna UB",
                        nim = currentUser?.nim ?: "-",
                        studyProgram = "FILKOM UB",
                        phone = currentUser?.phone ?: "-",
                        avatarUrl = null,
                        itemsReported = userReportsCount,
                        claimsDone = 0,
                        claimsOngoing = userClaimsOngoingCount,
                        rating = userRating,
                        reviewCount = userReviewCount
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = fallbackProfile,
                            error = null
                        )
                    }
                }
        }
    }

    fun save(name: String, nim: String, study: String, phone: String) {
        val current = _uiState.value.profile ?: return
        val updated = current.copy(
            fullName = name.trim(),
            nim = nim.trim(),
            studyProgram = study.trim(),
            phone = phone.trim()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.updateProfile(updated) }
                .onSuccess { _uiState.update { it.copy(isLoading = false, profile = updated, saved = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun uploadAvatar(userId: String, bytes: ByteArray) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.uploadAvatar(userId, bytes) }
                .onSuccess { load(userId) }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun consumeSaved() {
        _uiState.update { it.copy(saved = false) }
    }
}

class ProfileViewModelFactory(
    private val repository: ProfileRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
