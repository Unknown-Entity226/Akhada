package com.unknown.akhada.models

enum class TaskDifficulty {
    EASY, MEDIUM, HARD, ULTIMATE
}

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: TaskDifficulty,
    val points: Int
)
