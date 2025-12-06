package com.example.vitalease.models

import java.util.UUID

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String, // 😊, 😢, 😡, 😴, 🥳, etc.
    val moodLevel: Int, // 1-5 scale for charting
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String // Format: yyyy-MM-dd
)