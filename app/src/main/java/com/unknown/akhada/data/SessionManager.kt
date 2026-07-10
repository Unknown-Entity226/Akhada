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
        private const val KEY_AGE = "user_age"
        private const val KEY_GENDER = "user_gender"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_IMAGE_URI = "user_image_uri"
        private const val KEY_POINTS = "user_points"
        
        // Mock fallbacks
        private const val MOCK_USERNAME = "Aarav Gupta"
        private const val MOCK_AGE = "25"
        private const val MOCK_GENDER = "Male"
        private const val MOCK_PHONE = "+91 9876543210"
        private const val MOCK_EMAIL = "aarav.gupta@akhada.com"
        private const val MOCK_POINTS = 450
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) || prefs.getString(KEY_TOKEN, null) != null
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
        prefs.edit().putString(KEY_USERNAME, username).apply()
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, MOCK_USERNAME) ?: MOCK_USERNAME
    }

    fun setAge(age: String) {
        prefs.edit().putString(KEY_AGE, age).apply()
    }

    fun getAge(): String {
        return prefs.getString(KEY_AGE, MOCK_AGE) ?: MOCK_AGE
    }

    fun setGender(gender: String) {
        prefs.edit().putString(KEY_GENDER, gender).apply()
    }

    fun getGender(): String {
        return prefs.getString(KEY_GENDER, MOCK_GENDER) ?: MOCK_GENDER
    }

    fun setPhone(phone: String) {
        prefs.edit().putString(KEY_PHONE, phone).apply()
    }

    fun getPhone(): String {
        return prefs.getString(KEY_PHONE, MOCK_PHONE) ?: MOCK_PHONE
    }

    fun setEmail(email: String) {
        prefs.edit().putString(KEY_EMAIL, email).apply()
    }

    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, MOCK_EMAIL) ?: MOCK_EMAIL
    }

    fun setImageUri(uri: String?) {
        prefs.edit().putString(KEY_IMAGE_URI, uri).apply()
    }

    fun getImageUri(): String? {
        return prefs.getString(KEY_IMAGE_URI, null)
    }

    fun setPoints(points: Int) {
        prefs.edit().putInt(KEY_POINTS, points).apply()
    }

    fun getPoints(): Int {
        return prefs.getInt(KEY_POINTS, MOCK_POINTS)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun toggleMockLogin(enable: Boolean) {
        if (enable) {
            saveLoginSession(MOCK_USERNAME, "mock_token_123")
        } else {
            clearSession()
        }
    }
}
