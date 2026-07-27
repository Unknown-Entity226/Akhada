package com.unknown.akhada.network

import com.google.gson.annotations.SerializedName

/**
 * Pydantic-Aligned Data Contract for User Registration.
 */
data class UserRegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone_number") val phoneNumber: String, 
    @SerializedName("password") val password: String,         
    @SerializedName("age") val age: Int,
    @SerializedName("gender") val gender: String, // male, female, or other
    @SerializedName("role") val role: String = "client",
)

/**
 * Pydantic-Aligned Data Contract for User Login.
 * Matches backend 'UserLogin' schema requiring full_name, email, and password.
 */
data class UserLoginRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

/**
 * Explicit mapping for User Profile response from GET /users/me.
 */
data class UserProfileResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("age") val age: Int,
    @SerializedName("gender") val gender: String,
    @SerializedName("role") val role: String,
    @SerializedName("gym_id") val gymId: Int? = null,
    @SerializedName("created_at") val createdAt: String,
)

/**
 * Data class for joining a gym.
 */
data class JoinGymRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("gym_id") val gymId: Int,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("status") val status: String = "active",
)

/**
 * Response payload for user registration confirmation.
 */
data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId: Int,
)

/**
 * Response payload for user login (OAuth2 compatible token bundle).
 */
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("role") val role: String,
)
