package com.example.vitalease.models

import java.util.UUID

data class HydrationLog(
    val id: String = UUID.randomUUID().toString(),
    val amount: Int = 250, // ml
    val timestamp: Long = System.currentTimeMillis(),
    val date: String // Format: yyyy-MM-dd
)

data class HydrationSettings(
    var dailyGoal: Int = 2000, // ml
    var reminderInterval: Int = 120, // minutes
    var reminderEnabled: Boolean = true,
    var glassSize: Int = 250 // ml
)