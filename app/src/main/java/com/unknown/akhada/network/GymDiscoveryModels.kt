package com.unknown.akhada.network

import com.google.gson.annotations.SerializedName

/**
 * Filter criteria for gym discovery, aligned with backend Pydantic schema.
 */
data class GymDiscoveryFilters(
    @SerializedName("price_tiers") val price_tiers: List<String>? = null,
    @SerializedName("trainer_loads") val trainer_loads: List<String>? = null,
    @SerializedName("amenities") val amenities: List<String>? = null,
    @SerializedName("equipment") val equipment: List<String>? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("membership_type") val membership_type: String? = null,
    @SerializedName("open_now") val open_now: Boolean? = null
)

/**
 * Request payload for gym discovery.
 */
data class GymDiscoveryRequest(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("radius_km") val radius_km: Double = 5.0,
    @SerializedName("query") val query: String? = null, // Added to support search bar
    @SerializedName("filters") val filters: GymDiscoveryFilters
)

/**
 * Individual gym result item mapped precisely to backend payload.
 */
data class GymDiscoveryResult(
    @SerializedName("source") val source: String,
    @SerializedName("gym_id") val gymId: Int?,
    @SerializedName("google_place_id") val googlePlaceId: String?,
    @SerializedName("gym_name") val gymName: String,
    @SerializedName("description") val description: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("distance_km") val distanceKm: Double?,
    @SerializedName("monthly_fee") val monthlyFee: Int?,
    @SerializedName("price_tier") val priceTier: String?,
    @SerializedName("trainer_count") val trainerCount: Int?,
    @SerializedName("trainer_load") val trainerLoad: String?,
    @SerializedName("amenities") val amenities: List<String>,
    @SerializedName("open_now") val openNow: Boolean?,
    @SerializedName("google_rating") val googleRating: Double?
)

/**
 * Aggregated response for gym discovery.
 */
data class GymDiscoveryResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("radius_km") val radius_km: Double,
    @SerializedName("result_count") val result_count: Int,
    @SerializedName("results") val results: List<GymDiscoveryResult>
)

/**
 * Error response model for rate limiting (HTTP 429).
 */
data class RateLimitResponse(
    @SerializedName("status") val status: String,
    @SerializedName("cooldown_seconds") val cooldown_seconds: Int,
    @SerializedName("message") val message: String
)
