package com.fitai.fitai.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val fitnessGoal: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
