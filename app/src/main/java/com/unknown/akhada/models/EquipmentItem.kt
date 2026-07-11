package com.unknown.akhada.models

data class EquipmentItem(
    val id: Int,
    val name: String,
    val category: String, // e.g., "Chest", "Back", "Legs"
    val thumbnailResId: Int,
    val isAvailableLocally: Boolean,
)
