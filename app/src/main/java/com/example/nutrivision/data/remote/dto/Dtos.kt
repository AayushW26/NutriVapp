package com.example.nutrivision.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AuthRequest(
    @Json(name = "username") val username: String,
    @Json(name = "password") val password: String,
    @Json(name = "email") val email: String? = null
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access_token") val accessToken: String
)

@JsonClass(generateAdapter = true)
data class ProfileDto(
    @Json(name = "name") val name: String,
    @Json(name = "age") val age: Int,
    @Json(name = "weight") val weight: Float,
    @Json(name = "height") val height: Float,
    @Json(name = "activity_level") val activityLevel: String,
    @Json(name = "goal") val goal: String
)

@JsonClass(generateAdapter = true)
data class MealDto(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "food_name") val foodName: String,
    @Json(name = "calories") val calories: Float,
    @Json(name = "protein") val protein: Float,
    @Json(name = "carbs") val carbs: Float,
    @Json(name = "fat") val fat: Float,
    @Json(name = "timestamp") val timestamp: String? = null
)
