package com.three.tech.quickconvert.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

interface OnboardingPreferences {
    fun isOnboardingCompleted(): Boolean
    fun setOnboardingCompleted(completed: Boolean)
}

class SharedPreferencesOnboardingPreferences(
    context: Context
) : OnboardingPreferences {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun isOnboardingCompleted(): Boolean {
        return sharedPreferences.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    override fun setOnboardingCompleted(completed: Boolean) {
        sharedPreferences.edit(commit = true) {
            putBoolean(KEY_ONBOARDING_COMPLETED, completed)
        }
    }

    companion object {
        const val PREFS_NAME = "quick_convert_onboarding_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
