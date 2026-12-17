package com.example.pocketflagshipstore.model

data class UserFeedback(
    val id: String,
    val phoneId: String,
    val modelName: String,
    val rating: Float,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)
