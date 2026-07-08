package com.unknown.akhada.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "akhada_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USERNAME = "username"
        private const val KEY_TOKEN = "access_token"
        
        // Mock fallback for testing
        private const val MOCK_USERNAME = "Aarav Gupta"
    }

    /**
     * Checks if user is logged in. 
     * For design validation, returns true if token exists OR if manually forced for testing.
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) || prefs.getString(KEY_TOKEN, null) != null
    }

    fun saveLoginSession(username: String, token: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USERNAME, username)
            putString(KEY_TOKEN, token)
            apply()
        }
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, MOCK_USERNAME) ?: MOCK_USERNAME
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    /**
     * Helper to manually toggle state for design validation as requested
     */
    fun toggleMockLogin(enable: Boolean) {
        if (enable) {
            saveLoginSession(MOCK_USERNAME, "mock_token_123")
        } else {
            clearSession()
        }
    }
}
