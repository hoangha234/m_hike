package com.example.mhike.data.model

data class Observation(
    val id: Long = 0L,
    val hikeId: Long,
    val observation: String,
    val time: String,
    val comments: String?
)
