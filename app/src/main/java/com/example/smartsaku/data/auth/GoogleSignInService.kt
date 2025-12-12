package com.example.smartsaku.data.auth

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.example.smartsaku.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class GoogleSignInService(private val context: Context) {

    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(BuildConfig.GOOGLE_CLIENT_ID)
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    suspend fun signIn(): GoogleSignInResult {
        return try {
            Log.d(TAG, "Starting Google Sign-In process")
            Log.d(TAG, "Using Client ID: ${BuildConfig.GOOGLE_CLIENT_ID}")

            // First, try to get the last signed-in account
            val lastAccount = GoogleSignIn.getLastSignedInAccount(context)
            if (lastAccount != null && !GoogleSignIn.hasPermissions(lastAccount)) {
                Log.d(TAG, "Found cached account, using it")
                return handleSignInResult(lastAccount)
            }

            // For testing purposes, let's check if we can at least create the client properly
            val signInIntent = googleSignInClient.signInIntent
            Log.d(TAG, "GoogleSignInClient created successfully")

            // Since we can't launch the intent from here, return a helpful message
            GoogleSignInResult.Error("Ready for Google Sign-In. Please implement Activity launcher for proper integration.")

        } catch (e: Exception) {
            Log.e(TAG, "Error during Google Sign-In setup: ${e.message}", e)
            GoogleSignInResult.Error("Setup error: ${e.message}")
        }
    }

    fun handleSignInResult(account: GoogleSignInAccount?): GoogleSignInResult {
        return if (account != null) {
            Log.d(TAG, "Google Sign-In successful")
            GoogleSignInResult.Success(
                data = GoogleUserInfo(
                    userId = account.id ?: "",
                    username = account.displayName,
                    profilePictureUrl = account.photoUrl?.toString(),
                    token = account.idToken ?: ""
                )
            )
        } else {
            Log.e(TAG, "Google Sign-In failed: account is null")
            GoogleSignInResult.Error("Sign-in failed: No account received")
        }
    }

    companion object {
        private const val TAG = "GoogleSignInService"
    }
}

sealed class GoogleSignInResult {
    data class Success(val data: GoogleUserInfo) : GoogleSignInResult()
    data class Error(val message: String) : GoogleSignInResult()
    object Cancelled : GoogleSignInResult()
}

data class GoogleUserInfo(
    val userId: String,
    val username: String?,
    val profilePictureUrl: String?,
    val token: String
)