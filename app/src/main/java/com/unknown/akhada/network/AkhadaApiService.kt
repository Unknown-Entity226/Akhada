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
     * Lists all membership plans.
     */
    @GET("/membership-plans/")
    suspend fun getMembershipPlans(): Response<List<MembershipPlan>>

    /**
     * Purchase a user membership.
     */
    @POST("/user-memberships/")
    suspend fun purchaseMembership(
        @Body request: UserMembershipPurchaseRequest
    ): Response<UserMembershipPurchaseResponse>

    /**
     * Retrieves reward points for the authenticated user.
     */
    @GET("/rewards/my")
    suspend fun getMyRewards(): Response<List<RewardItem>>

    // --- Owner Specific Endpoints ---

    /**
     * Creates a new gym.
     */
    @POST("/gyms/")
    suspend fun createGym(
        @Body request: GymCreate
    ): Response<GymCreateResponse>

    /**
     * Updates an existing gym.
     */
    @retrofit2.http.PUT("/gyms/{gym_id}")
    suspend fun updateGym(
        @retrofit2.http.Path("gym_id") gymId: Int,
        @Body request: GymCreate
    ): Response<GymResponse>

    /**
     * Retrieves gym details.
     */
    @GET("/gyms/{gym_id}")
    suspend fun getGym(
        @retrofit2.http.Path("gym_id") gymId: Int
    ): Response<GymResponse>

    /**
     * Retrieves the dashboard for a specific gym.
     */
    @GET("/dashboard/gyms/{gym_id}")
    suspend fun getGymDashboard(
        @retrofit2.http.Path("gym_id") gymId: Int
    ): Response<DashboardResponse>

    /**
     * Registers a new trainer for the gym.
     */
    @POST("/trainers/")
    suspend fun createTrainer(
        @Body request: TrainerCreate
    ): Response<TrainerResponse>

    /**
     * Lists all trainers.
     */
    @GET("/trainers/")
    suspend fun getAllTrainers(): Response<List<TrainerListItem>>

    /**
     * Assigns a member to a trainer.
     */
    @POST("/trainer-assignments/")
    suspend fun assignTrainer(
        @Body request: TrainerAssignmentCreate
    ): Response<Void>
}
