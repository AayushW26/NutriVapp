package com.example.nutrivision.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 0,
    val name: String = "",
    val age: Int = 0,
    val weight: Float = 0f, // kg
    val height: Float = 0f, // cm
    val activityLevel: String = "Sedentary",
    val goal: String = "Maintain Weight"
) {
    val bmi: Float
        get() = if (height > 0) weight / ((height / 100) * (height / 100)) else 0f

    val bmiCategory: String
        get() = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25 -> "Normal weight"
            bmi < 30 -> "Overweight"
            else -> "Obesity"
        }
}
