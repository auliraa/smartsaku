package com.example.smartsaku.data.repository

import android.content.Context
import com.example.smartsaku.data.auth.GoogleSignInService
import com.example.smartsaku.data.auth.GoogleSignInResult
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val context: Context? = null
) {

    private val firebaseAuth = FirebaseAuth.getInstance()

    companion object {
        // Shared singleton state across all instances
        private var isLoggedIn = false
        private var currentUserId: String? = null
        private var currentUserEmail: String? = null

        // Initialize with test user for development
        fun initializeTestUser() {
            isLoggedIn = true
            currentUserId = "00000000-0000-0000-0000-000000000001"
            currentUserEmail = "test@smartsaku.app"
        }
    }

    suspend fun signOut(): Result<Unit> {
        try {
            // Sign out from Firebase
            firebaseAuth.signOut()

            // Sign out from Google if context is available
            if (context != null) {
                val googleSignInService = GoogleSignInService(context)
                when (val result = googleSignInService.signOut()) {
                    is GoogleSignInResult.Success -> {
                        // Google sign-out successful
                    }
                    is GoogleSignInResult.Error -> {
                        // Log the error but don't fail the entire operation
                        // since Firebase sign-out was successful
                        println("Google sign-out failed: ${result.message}")
                    }
                    is GoogleSignInResult.Cancelled -> {
                        println("Google sign-out was cancelled")
                    }
                }
            }

            // Clear local state
            isLoggedIn = false
            currentUserId = null
            currentUserEmail = null

            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun isUserLoggedIn(): Boolean {
        return isLoggedIn
    }

    fun getCurrentUserId(): String? {
        // Check Firebase Auth first, then fall back to local state
        return firebaseAuth.currentUser?.uid ?: currentUserId
    }

    fun getCurrentUserEmail(): String? {
        // Check Firebase Auth first, then fall back to local state
        return firebaseAuth.currentUser?.email ?: currentUserEmail
    }

    suspend fun signInWithGoogle(): Result<Unit> {
        return if (context != null) {
            val googleSignInService = GoogleSignInService(context)
            when (val result = googleSignInService.signInSilently()) {
                is GoogleSignInResult.Success -> {
                    isLoggedIn = true
                    currentUserId = result.data.userId
                    currentUserEmail = result.data.username
                    Result.success(Unit)
                }
                is GoogleSignInResult.Error -> {
                    Result.failure(Exception(result.message))
                }
                is GoogleSignInResult.Cancelled -> {
                    Result.failure(Exception("Google Sign-In was cancelled"))
                }
            }
        } else {
            Result.failure(Exception("Context is required for Google Sign-In"))
        }
    }

    suspend fun handleGoogleSignInAccount(account: GoogleSignInAccount?): Result<Unit> {
        return try {
            if (account?.idToken != null) {
                // Sign in to Firebase with the Google ID token
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                val authResult = firebaseAuth.signInWithCredential(credential).await()

                val firebaseUser = authResult.user
                if (firebaseUser != null) {
                    // Update local state
                    isLoggedIn = true
                    currentUserId = firebaseUser.uid
                    currentUserEmail = firebaseUser.email

                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Firebase authentication failed"))
                }
            } else {
                Result.failure(Exception("Google ID token is null"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Firebase sign-in failed: ${e.message}"))
        }
    }

}
