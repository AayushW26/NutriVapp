package com.example.nutrivision.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_logs")
data class MealLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val foodName: String,
    val calories: Float,
    val protein: Float, // grams
    val carbs: Float,   // grams
    val fat: Float,     // grams
    val imageUrl: String? = null
)
