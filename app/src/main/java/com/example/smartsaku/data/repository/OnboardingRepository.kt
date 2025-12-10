package com.example.smartsaku.data.repository

import android.content.Context
import android.content.SharedPreferences

class OnboardingRepository(context: Context) {

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences("smart_saku_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_FIRST_LAUNCH = "is_first_launch"
    }

    fun isFirstLaunch(): Boolean {
        return sharedPrefs.getBoolean(KEY_FIRST_LAUNCH, true)
    }

    fun setOnboardingCompleted() {
        sharedPrefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply()
    }

    fun resetOnboarding() {
        sharedPrefs.edit().putBoolean(KEY_FIRST_LAUNCH, true).apply()
    }
}