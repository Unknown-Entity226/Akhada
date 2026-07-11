package com.unknown.akhada.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/**
 * Retrofit interface for Akhada authentication and user management.
 */
interface AkhadaApiService {

    /**
     * Registers a new user.
     * Maps to POST /auth/register on the FastAPI server.
     */
    @POST("/auth/register")
    suspend fun registerUser(
        @Body request: UserCreateRequest,
    ): Response<RegisterResponse>

    /**
     * Authenticates a user and returns an access token.
     * Maps to POST /auth/login (Form URL Encoded) on the FastAPI server.
     */
    @FormUrlEncoded
    @POST("/auth/login")
    suspend fun loginUser(
        @Field("username") email: String,
        @Field("password") password: String
    ): Response<LoginResponse>
}
