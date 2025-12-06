package com.example.vitalease.models

import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var description: String = "",
    var icon: String = "🎯", // Default icon
    var isCompletedToday: Boolean = false,
    var streak: Int = 0,
    var totalCompletions: Int = 0,
    var createdAt: Long = System.currentTimeMillis(),
    var lastCompletedDate: String = "" // Format: yyyy-MM-dd
)