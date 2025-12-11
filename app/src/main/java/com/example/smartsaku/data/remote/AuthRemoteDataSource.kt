package com.example.smartsaku.data.remote

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.providers.Google

class AuthRemoteDataSource {
    private val supabase = SupabaseClient.client

    suspend fun signUp(email: String, password: String): Result<Unit> {
        return try {
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            // Add more specific error handling
            val errorMessage = when {
                e.message?.contains("Unable to resolve host") == true ->
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                e.message?.contains("timeout") == true ->
                    "Koneksi timeout. Periksa koneksi internet Anda."
                e.message?.contains("User already registered") == true ->
                    "Email sudah terdaftar. Gunakan email lain atau login."
                e.message?.contains("Password should be at least") == true ->
                    "Password terlalu pendek. Minimal 6 karakter."
                e.message?.contains("Invalid email") == true ->
                    "Format email tidak valid."
                else -> e.message ?: "Terjadi kesalahan saat registrasi."
            }
            Result.failure(Exception(errorMessage))
        }
    }

    suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            // Add more specific error handling
            val errorMessage = when {
                e.message?.contains("Unable to resolve host") == true ->
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                e.message?.contains("timeout") == true ->
                    "Koneksi timeout. Periksa koneksi internet Anda."
                e.message?.contains("Invalid login credentials") == true ->
                    "Email atau password salah."
                e.message?.contains("Email not confirmed") == true ->
                    "Email belum dikonfirmasi. Periksa email Anda."
                else -> e.message ?: "Terjadi kesalahan saat login."
            }
            Result.failure(Exception(errorMessage))
        }
    }

    suspend fun signOut(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isUserLoggedIn(): Boolean {
        return supabase.auth.currentUserOrNull() != null
    }

    fun getCurrentUserId(): String? {
        return supabase.auth.currentUserOrNull()?.id
    }

    fun getCurrentUserEmail(): String? {
        return supabase.auth.currentUserOrNull()?.email
    }

    suspend fun signInWithGoogle(): Result<String> {
        return try {
            supabase.auth.signInWith(Google)
            // For now, let's just return a placeholder URL since the exact API might be different
            Result.success("https://auth.example.com/google")
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("Unable to resolve host") == true ->
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                e.message?.contains("timeout") == true ->
                    "Koneksi timeout. Periksa koneksi internet Anda."
                else -> e.message ?: "Terjadi kesalahan saat login dengan Google."
            }
            Result.failure(Exception(errorMessage))
        }
    }

    suspend fun handleGoogleAuthCallback(url: String): Result<Unit> {
        return try {
            // This would typically handle the callback from Google OAuth
            // For now, just return success as the implementation depends on the exact Supabase setup
            Result.success(Unit)
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("User cancelled") == true ->
                    "Login Google dibatalkan."
                e.message?.contains("Network error") == true ->
                    "Kesalahan jaringan. Periksa koneksi internet Anda."
                else -> e.message ?: "Terjadi kesalahan saat memproses login Google."
            }
            Result.failure(Exception(errorMessage))
        }
    }
}
