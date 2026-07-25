package com.unknown.akhada.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Retrofit interface for Akhada authentication and gym management.
 */
interface AkhadaApiService {

    /**
     * Registers a new user with consolidated Pydantic alignment.
     * Target: POST /auth/register
     */
    @POST("/auth/register")
    suspend fun registerUser(
        @Body request: UserRegisterRequest,
    ): Response<RegisterResponse>

    /**
     * Authenticates a user based on the UserLogin schema (JSON Body).
     * Target: POST /auth/login
     */
    @POST("/auth/login")
    suspend fun loginUser(
        @Body request: UserLoginRequest,
    ): Response<LoginResponse>

    /**
     * Retrieves the current authenticated user's profile.
     * Target: GET /users/me
     */
    @GET("/users/me")
    suspend fun getCurrentUser(): Response<UserProfileResponse>

    /**
     * Enrolls a user in a gym.
     */
    @POST("/api/v1/memberships/join")
    suspend fun joinGym(
        @Body request: JoinGymRequest,
    ): Response<Void>

    /**
     * Searches for gyms based on location and filters.
     */
    @POST("/api/v1/gyms/search")
    suspend fun searchGyms(
        @Body request: GymSearchRequest
    ): Response<List<GymResponseItem>>

    /**
     * Enhanced gym discovery with rich filtering.
     */
    @POST("/gym-discovery/search")
    suspend fun discoverGyms(
        @Body request: GymDiscoveryRequest
    ): Response<GymDiscoveryResponse>
}
