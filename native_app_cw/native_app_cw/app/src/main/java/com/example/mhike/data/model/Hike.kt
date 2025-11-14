package com.example.mhike.data.model

data class Hike(
    val id: Long = 0L,
    val name: String,
    val location: String,
    val date: String,
    val parkingAvailable: Boolean,
    val length: Double,
    val difficulty: String,
    val description: String?,
    val weatherCondition: String?,
    val equipmentNeeded: String?
)
