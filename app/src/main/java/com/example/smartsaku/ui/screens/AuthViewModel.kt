package com.example.smartsaku.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.data.repository.AuthRepository
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.example.smartsaku.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class AuthViewModel(
    private val context: Context? = null,
    private val authRepository: AuthRepository = AuthRepository(context = context)
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    var googleSignInLauncher: ActivityResultLauncher<Intent>? = null

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        val isLoggedIn = authRepository.isUserLoggedIn()
        _uiState.value = _uiState.value.copy(isLoggedIn = isLoggedIn)
    }


    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = _uiState.value.copy(isLoggedIn = false)
        }
    }

    fun signInWithGoogle() {
        if (context == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Context not available for Google Sign-In"
            )
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        try {
            Log.d("AuthViewModel", "Starting Google Sign-In with Client ID: ${context.getString(R.string.default_web_client_id)}")
            Log.d("AuthViewModel", "Package name: ${context.packageName}")

            val existingAccount = GoogleSignIn.getLastSignedInAccount(context)
            if (existingAccount != null) {
                Log.d("AuthViewModel", "Found existing account: ${existingAccount.email}")
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                GoogleSignIn.getClient(context, gso).signOut()
            }

            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .requestProfile()
                .build()

            val googleSignInClient = GoogleSignIn.getClient(context, gso)

            googleSignInClient.signOut()

            val signInIntent = googleSignInClient.signInIntent

            Log.d("AuthViewModel", "Google Sign-In client created successfully")

            googleSignInLauncher?.launch(signInIntent) ?: run {
                Log.e("AuthViewModel", "Google Sign-In launcher not initialized")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Google Sign-In launcher not initialized"
                )
            }
        } catch (e: Exception) {
            Log.e("AuthViewModel", "Error starting Google Sign-In: ${e.message}", e)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "Error starting Google Sign-In: ${e.message}"
            )
        }
    }

    fun handleGoogleSignInResult(data: Intent?) {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Handling Google Sign-In result")
                val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                val account = task.getResult(ApiException::class.java)

                Log.d("AuthViewModel", "Google Sign-In successful: ${account?.email}")
                val result = authRepository.handleGoogleSignInAccount(account)

                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            errorMessage = null
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Login Google gagal: ${error.message}"
                        )
                    }
                )
            } catch (e: ApiException) {
                Log.e("AuthViewModel", "ApiException: Status Code=${e.statusCode}, Message=${e.message}", e)
                val errorMessage = when (e.statusCode) {
                    10 -> "Login Google belum siap. Coba lagi beberapa saat."
                    12501 -> "Login dibatalkan."
                    7 -> "Koneksi internet bermasalah. Cek jaringan kamu ya."
                    8 -> "Terjadi kesalahan sistem. Silakan coba lagi nanti."
                    16 -> "Layanan login belum tersedia. Coba lagi nanti."
                    else -> "Gagal login dengan Google. Silakan coba lagi. (${e.statusCode}): ${e.message}"
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = errorMessage
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Unexpected error: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
