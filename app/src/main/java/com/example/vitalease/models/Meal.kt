package com.example.vitalease.models

import java.io.Serializable
import java.util.*

data class Meal(
    var id: String = UUID.randomUUID().toString(),
    var name: String = "",
    var calories: Int = 0,
    var type: String = "",     // breakfast / lunch / dinner
    var date: String = "",     // yyyy-MM-dd
    var time: String = "",     // HH:mm
    var notes: String = ""
) : Serializable
