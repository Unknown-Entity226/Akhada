package com.unknown.akhada.network

import com.google.gson.annotations.SerializedName

/**
 * Request payload for gym searching.
 */
data class GymSearchRequest(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("filters") val filters: Map<String, String>? = null,
)

/**
 * Item representing a gym response from the backend.
 */
data class GymResponseItem(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("pricing_tier") val pricingTier: String,
    @SerializedName("current_trainer_load") val trainerLoad: String,
    @SerializedName("rating") val rating: Double
)
