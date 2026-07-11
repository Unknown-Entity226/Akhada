package com.unknown.akhada.models

/**
 * Data-bound state object for Gym Discovery filtering.
 * Maps UI selections to backend-compatible query parameters.
 */
data class GymFilters(
    var trainerLoad: String? = null,
    var maxPrice: Int? = null,
    var facilityType: String? = null,
    var equipment: MutableSet<String> = mutableSetOf(),
) {
    /**
     * Maps local state into a flat Map of strings for REST API query filtering.
     * Compatible with Python FastAPI endpoint dependencies.
     */
    fun toMap(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        
        trainerLoad?.let { map["trainer_load"] = it }
        maxPrice?.let { map["max_price"] = it.toString() }
        facilityType?.let { map["facility_type"] = it }
        
        if (equipment.isNotEmpty()) {
            map["equipment"] = equipment.joinToString(",")
        }
        
        return map
    }
}
