package com.example.vitalease.models

data class Exercise(
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var durationMinutes: Int = 0,
    var caloriesBurned: Int = 0,
    var date: String = "",
    var time: String = ""
)
