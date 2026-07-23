package com.unknown.akhada.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Dedicated API interface for Gym Discovery services.
 */
interface GymDiscoveryApiService {

    /**
     * Executes the nearby gym search discovery pipeline.
     * Matches the Python FastAPI endpoint precisely.
     */
    @POST("gym-discovery/search")
    suspend fun searchNearbyGyms(
        @Body body: GymDiscoveryRequest
    ): Response<GymDiscoveryResponse>
}
