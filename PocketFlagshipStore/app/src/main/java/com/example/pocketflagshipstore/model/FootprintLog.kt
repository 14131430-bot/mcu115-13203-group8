package com.example.pocketflagshipstore.model

data class FootprintLog(
    val id: Long = System.currentTimeMillis(),
    val pageTitle: String,
    val timeSpentSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)
