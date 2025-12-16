package com.example.smartsaku.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserProfile(
    val name: String,
    val email: String,
    val profilePictureUrl: String?,
    val joinedDate: String
)

data class ProfileUiState(
    val isLoading: Boolean = false,
    val userProfile: UserProfile? = null,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val firebaseAuth = FirebaseAuth.getInstance()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            try {
                val currentUser = firebaseAuth.currentUser
                if (currentUser != null) {
                    val userProfile = UserProfile(
                        name = currentUser.displayName ?: "SmartSaku User",
                        email = currentUser.email ?: "smartsaku@example.com",
                        profilePictureUrl = currentUser.photoUrl?.toString(),
                        joinedDate = formatJoinDate(currentUser.metadata?.creationTimestamp)
                    )
                    _uiState.value = ProfileUiState(
                        isLoading = false,
                        userProfile = userProfile
                    )
                } else {
                    _uiState.value = ProfileUiState(
                        isLoading = false,
                        errorMessage = "User not authenticated"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    errorMessage = "Failed to load profile: ${e.message}"
                )
            }
        }
    }

    private fun formatJoinDate(timestamp: Long?): String {
        return if (timestamp != null) {
            val date = java.util.Date(timestamp)
            val formatter = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault())
            formatter.format(date)
        } else {
            "Desember 2024"
        }
    }

    fun refreshProfile() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        loadUserProfile()
    }
}