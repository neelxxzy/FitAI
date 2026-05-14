package com.fitai.fitai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val type: String = "",
    val durationMinutes: Int = 0,
    val calories: Int = 0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
