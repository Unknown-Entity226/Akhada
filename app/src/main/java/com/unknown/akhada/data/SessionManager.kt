package com.unknown.akhada.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "akhada_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FULL_NAME = "user_full_name" // Decoupled Name key
        private const val KEY_EMAIL = "user_email"         // Decoupled Email key
        private const val KEY_TOKEN = "access_token"
        private const val KEY_AGE = "user_age"
        private const val KEY_GENDER = "user_gender"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_LOCATION = "user_location"
        private const val KEY_FITNESS_LEVEL = "user_fitness_level"
        private const val KEY_IMAGE_URI = "user_image_uri"
        private const val KEY_POINTS = "user_points"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_WORKOUTS_COUNT = "workouts_count"
        private const val KEY_JOINED_GYM_NAME = "joined_gym_name"
        private const val KEY_GYM_ID = "gym_id"

        // Owner Specific
        private const val KEY_OWNER_GYM_NAME = "owner_gym_name"
        private const val KEY_OWNER_GYM_LOCATION = "owner_gym_location"
        private const val KEY_OWNER_MERCHANT_UPI = "owner_merchant_upi"

        // Trainer Specific
        private const val KEY_TRAINER_TARGET_GYM = "trainer_target_gym"
        private const val KEY_TRAINER_CERT_URI = "trainer_cert_uri"
        
        // Roles
        const val ROLE_MEMBER = "client"
        const val ROLE_TRAINER = "trainer"
        const val ROLE_OWNER = "owner"
        
        // Default Fallbacks
        private const val DEFAULT_USERNAME = "error"
        private const val DEFAULT_AGE = "error"
        private const val DEFAULT_GENDER = "error"
        private const val DEFAULT_PHONE = "error"
        private const val DEFAULT_EMAIL = "error"
        private const val DEFAULT_LOCATION = "error"
        private const val DEFAULT_FITNESS_LEVEL = "error"
        private const val DEFAULT_GYM_NAME = "error"
        private const val DEFAULT_UPI = "error"
        private const val DEFAULT_POINTS = 0

        // Test Credentials Registry
        private val TEST_CREDENTIALS = mapOf(
            "9625503693" to "member",
            "9876543210" to "owner",
            "1234567890" to "trainer",
        )
    }

    /**
     * Mock validation for testing credentials.
     */
    fun validateTestCredentials(phone: String, password: String): String? {
        val expectedPass = TEST_CREDENTIALS[phone]
        if ((expectedPass != null) && (expectedPass == password)) {
            return when (phone) {
                "9625503693" -> ROLE_MEMBER
                "9876543210" -> ROLE_OWNER
                "1234567890" -> ROLE_TRAINER
                else -> null
            }
        }
        return null
    }

    fun isLoggedIn(): Boolean {
        return (prefs.getBoolean(KEY_IS_LOGGED_IN, false) || (prefs.getString(KEY_TOKEN, null) != null))
    }

    /**
     * Save basic login session metadata.
     */
    fun saveLoginSession(email: String, token: String) {
        prefs.edit {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_EMAIL, email)
            putString(KEY_TOKEN, token)
        }
    }

    /**
     * Save complete user data bundle.
     */
    fun saveUserData(name: String, email: String, phone: String) {
        prefs.edit {
            putString(KEY_FULL_NAME, name)
            putString(KEY_EMAIL, email)
            putString(KEY_PHONE, phone)
        }
    }

    // --- Core Credentials (Explicitly Decoupled) ---

    fun setUsername(name: String) {
        prefs.edit { putString(KEY_FULL_NAME, name) }
    }

    fun getUsername(): String = prefs.getString(KEY_FULL_NAME, DEFAULT_USERNAME) ?: DEFAULT_USERNAME

    fun setEmail(email: String) {
        prefs.edit { putString(KEY_EMAIL, email) }
    }

    fun getEmail(): String = prefs.getString(KEY_EMAIL, DEFAULT_EMAIL) ?: DEFAULT_EMAIL

    fun setPhone(phone: String) {
        prefs.edit { putString(KEY_PHONE, phone) }
    }

    fun getPhone(): String = prefs.getString(KEY_PHONE, DEFAULT_PHONE) ?: DEFAULT_PHONE

    fun setUserId(id: Int) {
        prefs.edit { putInt(KEY_USER_ID, id) }
    }

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun setUserRole(role: String) {
        prefs.edit { putString(KEY_USER_ROLE, role) }
    }

    fun getUserRole(): String? = prefs.getString(KEY_USER_ROLE, null)

    // --- Demographic parameters (Member) ---

    fun setAge(age: String) {
        prefs.edit { putString(KEY_AGE, age) }
    }

    fun getAge(): String = prefs.getString(KEY_AGE, DEFAULT_AGE) ?: DEFAULT_AGE

    fun setGender(gender: String) {
        prefs.edit { putString(KEY_GENDER, gender) }
    }

    fun getGender(): String = prefs.getString(KEY_GENDER, DEFAULT_GENDER) ?: DEFAULT_GENDER

    fun setLocation(location: String) {
        prefs.edit { putString(KEY_LOCATION, location) }
    }

    fun getLocation(): String = prefs.getString(KEY_LOCATION, DEFAULT_LOCATION) ?: DEFAULT_LOCATION

    fun setFitnessLevel(level: String) {
        prefs.edit { putString(KEY_FITNESS_LEVEL, level) }
    }

    fun getFitnessLevel(): String = prefs.getString(KEY_FITNESS_LEVEL, DEFAULT_FITNESS_LEVEL) ?: DEFAULT_FITNESS_LEVEL

    // --- Business properties (Owner) ---

    fun setOwnerGymName(name: String) {
        prefs.edit { putString(KEY_OWNER_GYM_NAME, name) }
    }

    fun getOwnerGymName(): String = prefs.getString(KEY_OWNER_GYM_NAME, DEFAULT_GYM_NAME) ?: DEFAULT_GYM_NAME

    fun setOwnerGymLocation(location: String) {
        prefs.edit { putString(KEY_OWNER_GYM_LOCATION, location) }
    }

    fun getOwnerGymLocation(): String = prefs.getString(KEY_OWNER_GYM_LOCATION, DEFAULT_LOCATION) ?: DEFAULT_LOCATION

    fun setOwnerMerchantUpi(upi: String) {
        prefs.edit { putString(KEY_OWNER_MERCHANT_UPI, upi) }
    }

    fun getOwnerMerchantUpi(): String = prefs.getString(KEY_OWNER_MERCHANT_UPI, DEFAULT_UPI) ?: DEFAULT_UPI

    // --- Professional details (Trainer) ---

    fun setTrainerTargetGym(gym: String) {
        prefs.edit { putString(KEY_TRAINER_TARGET_GYM, gym) }
    }

    fun getTrainerTargetGym(): String = prefs.getString(KEY_TRAINER_TARGET_GYM, DEFAULT_GYM_NAME) ?: DEFAULT_GYM_NAME

    fun setTrainerCertUri(uri: String) {
        prefs.edit { putString(KEY_TRAINER_CERT_URI, uri) }
    }

    fun getTrainerCertUri(): String? = prefs.getString(KEY_TRAINER_CERT_URI, null)

    // --- App State & UI ---

    fun setImageUri(uri: String?) {
        prefs.edit { putString(KEY_IMAGE_URI, uri) }
    }

    fun getImageUri(): String? = prefs.getString(KEY_IMAGE_URI, null)

    fun getPoints(): Int = prefs.getInt(KEY_POINTS, DEFAULT_POINTS)

    fun addPoints(points: Int) {
        val current = getPoints()
        prefs.edit { putInt(KEY_POINTS, current + points) }
    }

    fun setOnboardingComplete(complete: Boolean) {
        prefs.edit { putBoolean(KEY_ONBOARDING_COMPLETE, complete) }
    }

    fun isOnboardingComplete(): Boolean = prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)

    fun setWorkoutsCount(count: Int) {
        prefs.edit { putInt(KEY_WORKOUTS_COUNT, count) }
    }

    fun getWorkoutsCount(): Int = prefs.getInt(KEY_WORKOUTS_COUNT, 0)

    fun setJoinedGymName(name: String?) {
        prefs.edit { putString(KEY_JOINED_GYM_NAME, name) }
    }

    fun getJoinedGymName(): String? = prefs.getString(KEY_JOINED_GYM_NAME, null)

    fun setGymId(id: Int?) {
        prefs.edit {
            if (id != null) {
                putInt(KEY_GYM_ID, id)
            } else {
                remove(KEY_GYM_ID)
            }
        }
    }

    fun getGymId(): Int? {
        val id = prefs.getInt(KEY_GYM_ID, -1)
        return if (id == -1) null else id
    }

    fun getAccessToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun clearSession() {
        prefs.edit { clear() }
    }
}
