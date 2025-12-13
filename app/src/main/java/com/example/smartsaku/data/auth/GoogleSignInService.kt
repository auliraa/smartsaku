package com.example.smartsaku.data.auth

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.example.smartsaku.R
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class GoogleSignInService(private val context: Context) {

    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    suspend fun signInSilently(): GoogleSignInResult {
        return try {
            Log.d(TAG, "Attempting silent sign-in")

            val lastAccount = GoogleSignIn.getLastSignedInAccount(context)
            if (lastAccount != null && GoogleSignIn.hasPermissions(lastAccount)) {
                Log.d(TAG, "Found cached account with permissions")
                return handleSignInResult(lastAccount)
            }

            Log.d(TAG, "No valid cached account found")
            GoogleSignInResult.Error("No cached sign-in available")

        } catch (e: Exception) {
            Log.e(TAG, "Error during silent sign-in: ${e.message}", e)
            GoogleSignInResult.Error("Silent sign-in failed: ${e.message}")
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

    suspend fun signOut(): GoogleSignInResult {
        return try {
            Log.d(TAG, "Signing out from Google")
            suspendCancellableCoroutine { continuation ->
                googleSignInClient.signOut()
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Google sign-out successful")
                            continuation.resume(GoogleSignInResult.Success(
                                data = GoogleUserInfo("", null, null, "")
                            ))
                        } else {
                            Log.e(TAG, "Google sign-out failed: ${task.exception?.message}")
                            continuation.resume(GoogleSignInResult.Error("Sign-out failed: ${task.exception?.message}"))
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during Google sign-out: ${e.message}", e)
            GoogleSignInResult.Error("Sign-out failed: ${e.message}")
        }
    }

    suspend fun revokeAccess(): GoogleSignInResult {
        return try {
            Log.d(TAG, "Revoking Google access")
            suspendCancellableCoroutine { continuation ->
                googleSignInClient.revokeAccess()
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Google access revoked successfully")
                            continuation.resume(GoogleSignInResult.Success(
                                data = GoogleUserInfo("", null, null, "")
                            ))
                        } else {
                            Log.e(TAG, "Google access revocation failed: ${task.exception?.message}")
                            continuation.resume(GoogleSignInResult.Error("Revoke access failed: ${task.exception?.message}"))
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during Google access revocation: ${e.message}", e)
            GoogleSignInResult.Error("Revoke access failed: ${e.message}")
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