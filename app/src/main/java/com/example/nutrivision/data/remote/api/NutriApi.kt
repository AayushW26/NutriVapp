package com.example.nutrivision.data.remote.api

import com.example.nutrivision.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface NutriApi {
    @POST("auth/register")
    suspend fun register(@Body request: AuthRequest): Response<Unit>

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @GET("profile")
    suspend fun getProfile(): Response<ProfileDto>

    @PUT("profile")
    suspend fun updateProfile(@Body profile: ProfileDto): Response<Unit>

    @GET("meals")
    suspend fun getMeals(): Response<List<MealDto>>

    @POST("meals")
    suspend fun logMeal(@Body meal: MealDto): Response<MealDto>

    @DELETE("meals/{id}")
    suspend fun deleteMeal(@Path("id") id: Long): Response<Unit>
}
