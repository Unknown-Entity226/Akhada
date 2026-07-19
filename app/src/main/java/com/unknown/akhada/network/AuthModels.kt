package com.unknown.akhada.network

import com.google.gson.annotations.SerializedName

/**
 * Pydantic-Aligned Data Contract for User Registration.
 * Keys strictly match Python FastAPI validation schemas to prevent 422 errors.
 */
data class UserRegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone_number") val phoneNumber: String, 
    @SerializedName("password") val password: String,         
    @SerializedName("age") val age: Int,
    @SerializedName("gender") val gender: String, // Expecting lowercase: male, female, or other
    @SerializedName("role") val role: String = "client",
)

/**
 * Pydantic-Aligned Data Contract for User Login.
 * Matches backend 'UserLogin' schema requiring 3 specific variables.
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
    @SerializedName("created_at") val createdAt: String,
)

/**
 * Response payload for user registration confirmation.
 */
data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId: Int
)

/**
 * Response payload for user login (OAuth2 compatible token bundle).
 */
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String
)
