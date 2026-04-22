package com.example.nutrivision.data.local.dao

import androidx.room.*
import com.example.nutrivision.data.local.entities.MealLog
import com.example.nutrivision.data.local.entities.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface NutriDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 0")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    // Meal Logs
    @Query("SELECT * FROM meal_logs ORDER BY timestamp DESC")
    fun getAllMealLogs(): Flow<List<MealLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(mealLog: MealLog)

    @Delete
    suspend fun deleteMealLog(mealLog: MealLog)

    @Query("SELECT SUM(calories) FROM meal_logs WHERE timestamp >= :startOfDay")
    fun getTodayTotalCalories(startOfDay: Long): Flow<Float?>

    @Query("SELECT SUM(protein) FROM meal_logs WHERE timestamp >= :startOfDay")
    fun getTodayTotalProtein(startOfDay: Long): Flow<Float?>

    @Query("SELECT SUM(carbs) FROM meal_logs WHERE timestamp >= :startOfDay")
    fun getTodayTotalCarbs(startOfDay: Long): Flow<Float?>

    @Query("SELECT SUM(fat) FROM meal_logs WHERE timestamp >= :startOfDay")
    fun getTodayTotalFat(startOfDay: Long): Flow<Float?>

    @Query("SELECT * FROM meal_logs WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayMealLogs(startOfDay: Long): Flow<List<MealLog>>
}
