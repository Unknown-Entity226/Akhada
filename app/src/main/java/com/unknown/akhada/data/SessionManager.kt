package com.unknown.akhada.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "akhada_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USERNAME = "username"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_AGE = "user_age"
        private const val KEY_GENDER = "user_gender"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_IMAGE_URI = "user_image_uri"
        private const val KEY_POINTS = "user_points"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        
        // Roles
        const val ROLE_MEMBER = "member"
        const val ROLE_TRAINER = "trainer"
        const val ROLE_OWNER = "owner"
        
        // Mock fallbacks
        private const val MOCK_USERNAME = "Aarav Gupta"
        private const val MOCK_AGE = "25"
        private const val MOCK_GENDER = "Male"
        private const val MOCK_PHONE = "+91 9876543210"
        private const val MOCK_EMAIL = "aarav.gupta@akhada.com"
        private const val MOCK_POINTS = 450

        // Test Credentials Registry
        private val TEST_CREDENTIALS = mapOf(
            "9625503693" to "member",
            "9876543210" to "owner",
            "1234567890" to "trainer"
        )
    }

    /**
     * Mock validation for testing credentials.
     */
    fun validateTestCredentials(phone: String, password: String): String? {
        val expectedPassword = TEST_CREDENTIALS[phone]
        return if (expectedPassword == password) expectedPassword else null
    }

    fun isLoggedIn(): Boolean {
        return (prefs.getBoolean(KEY_IS_LOGGED_IN, false) || (prefs.getString(KEY_TOKEN, null) != null))
    }

    fun saveLoginSession(username: String, token: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USERNAME, username)
            putString(KEY_TOKEN, token)
            putInt(KEY_POINTS, MOCK_POINTS)
            apply()
        }
    }

    fun setUsername(username: String) {
        prefs.edit { putString(KEY_USERNAME, username) }
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, MOCK_USERNAME) ?: MOCK_USERNAME
    }

    fun setAge(age: String) {
        prefs.edit { putString(KEY_AGE, age) }
    }

    fun getAge(): String {
        return prefs.getString(KEY_AGE, MOCK_AGE) ?: MOCK_AGE
    }

    fun setGender(gender: String) {
        prefs.edit { putString(KEY_GENDER, gender) }
    }

    fun getGender(): String {
        return prefs.getString(KEY_GENDER, MOCK_GENDER) ?: MOCK_GENDER
    }

    fun setPhone(phone: String) {
        prefs.edit { putString(KEY_PHONE, phone) }
    }

    fun getPhone(): String {
        return prefs.getString(KEY_PHONE, MOCK_PHONE) ?: MOCK_PHONE
    }

    fun setEmail(email: String) {
        prefs.edit { putString(KEY_EMAIL, email) }
    }

    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, MOCK_EMAIL) ?: MOCK_EMAIL
    }

    fun setImageUri(uri: String?) {
        prefs.edit { putString(KEY_IMAGE_URI, uri) }
    }

    fun getImageUri(): String? {
        return prefs.getString(KEY_IMAGE_URI, null)
    }

    fun getPoints(): Int {
        return prefs.getInt(KEY_POINTS, MOCK_POINTS)
    }

    fun setUserRole(role: String) {
        prefs.edit { putString(KEY_USER_ROLE, role) }
    }

    fun getUserRole(): String? {
        return prefs.getString(KEY_USER_ROLE, null)
    }

    fun setOnboardingComplete(complete: Boolean) {
        prefs.edit { putBoolean(KEY_ONBOARDING_COMPLETE, complete) }
    }

    fun isOnboardingComplete(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)
    }

    fun clearSession() {
        prefs.edit { clear() }
    }

    fun toggleMockLogin(enable: Boolean) {
        if (enable) {
            saveLoginSession(MOCK_USERNAME, "mock_token_123")
        } else {
            clearSession()
        }
    }
}
