package com.rustore.util

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "rustore_prefs",
        Context.MODE_PRIVATE
    )
    
    private val KEY_ONBOARDING_SHOWN = "onboarding_shown"
    
    fun isOnboardingShown(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_SHOWN, false)
    }
    
    fun setOnboardingShown() {
        prefs.edit().putBoolean(KEY_ONBOARDING_SHOWN, true).apply()
    }
}

