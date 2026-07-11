package com.unknown.akhada.network

import com.google.gson.annotations.SerializedName

/**
 * Request payload for user registration.
 */
data class UserCreateRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

/**
 * Response payload for user registration.
 */
data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId: Int
)

/**
 * Response payload for user login (OAuth2 compatible).
 */
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String
)
