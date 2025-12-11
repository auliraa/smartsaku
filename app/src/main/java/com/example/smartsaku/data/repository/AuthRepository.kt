package com.example.smartsaku.data.repository

import com.example.smartsaku.data.remote.AuthRemoteDataSource

class AuthRepository(
    private val authDataSource: AuthRemoteDataSource = AuthRemoteDataSource()
) {

    suspend fun signUp(email: String, password: String): Result<Unit> {
        return authDataSource.signUp(email, password)
    }

    suspend fun signIn(email: String, password: String): Result<Unit> {
        return authDataSource.signIn(email, password)
    }

    suspend fun signOut(): Result<Unit> {
        return authDataSource.signOut()
    }

    fun isUserLoggedIn(): Boolean {
        return authDataSource.isUserLoggedIn()
    }

    fun getCurrentUserId(): String? {
        return authDataSource.getCurrentUserId()
    }

    fun getCurrentUserEmail(): String? {
        return authDataSource.getCurrentUserEmail()
    }

    suspend fun signInWithGoogle(): Result<String> {
        return authDataSource.signInWithGoogle()
    }

    suspend fun handleGoogleAuthCallback(url: String): Result<Unit> {
        return authDataSource.handleGoogleAuthCallback(url)
    }
}
