package com.example.smartsaku.data.repository

import android.content.Context
import com.example.smartsaku.data.auth.GoogleSignInService
import com.example.smartsaku.data.auth.GoogleSignInResult
import com.google.android.gms.auth.api.signin.GoogleSignInAccount

class AuthRepository(
    private val context: Context? = null
) {
    // Simple in-memory storage for now - in production you'd use SharedPreferences
    private var isLoggedIn = false
    private var currentUserId: String? = null
    private var currentUserEmail: String? = null

    suspend fun signOut(): Result<Unit> {
        isLoggedIn = false
        currentUserId = null
        currentUserEmail = null
        return Result.success(Unit)
    }

    fun isUserLoggedIn(): Boolean {
        return isLoggedIn
    }

    fun getCurrentUserId(): String? {
        return currentUserId
    }

    fun getCurrentUserEmail(): String? {
        return currentUserEmail
    }

    suspend fun signInWithGoogle(): Result<Unit> {
        return if (context != null) {
            val googleSignInService = GoogleSignInService(context)
            when (val result = googleSignInService.signIn()) {
                is GoogleSignInResult.Success -> {
                    // Store user data from Google Sign-In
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
        return if (context != null && account != null) {
            val googleSignInService = GoogleSignInService(context)
            when (val result = googleSignInService.handleSignInResult(account)) {
                is GoogleSignInResult.Success -> {
                    // Store user data from Google Sign-In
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
            Result.failure(Exception("Invalid account or context"))
        }
    }

}
