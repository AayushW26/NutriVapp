package com.example.nutrivision.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrivision.data.local.NutriDatabase
import com.example.nutrivision.data.local.entities.MealLog
import com.example.nutrivision.data.local.entities.UserProfile
import com.example.nutrivision.data.remote.NetworkModule
import com.example.nutrivision.data.remote.dto.MealDto
import com.example.nutrivision.data.remote.dto.ProfileDto
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = NutriDatabase.getDatabase(application).nutriDao()
    private val api = NetworkModule.provideApi(application)

    private val startOfDay: Long
        get() = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    val userProfile: StateFlow<UserProfile?> = dao.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayMeals: StateFlow<List<MealLog>> = dao.getTodayMealLogs(startOfDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nutritionStats: StateFlow<NutritionStats> = combine(
        dao.getTodayTotalCalories(startOfDay),
        dao.getTodayTotalProtein(startOfDay),
        dao.getTodayTotalCarbs(startOfDay),
        dao.getTodayTotalFat(startOfDay)
    ) { calories, protein, carbs, fat ->
        NutritionStats(
            calories = calories ?: 0f,
            protein = protein ?: 0f,
            carbs = carbs ?: 0f,
            fat = fat ?: 0f
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionStats())

    val goals: StateFlow<NutritionGoals> = userProfile.map { profile ->
        if (profile != null && profile.weight > 0) {
            val baseCals = (10 * profile.weight + 6.25 * profile.height - 5 * profile.age + 5).toFloat()
            val multiplier = when (profile.activityLevel) {
                "Sedentary" -> 1.2f
                "Lightly Active" -> 1.375f
                "Moderately Active" -> 1.55f
                "Very Active" -> 1.725f
                else -> 1.9f
            }
            val targetCals = baseCals * multiplier
            NutritionGoals(
                calories = targetCals,
                protein = profile.weight * 1.8f,
                carbs = targetCals * 0.5f / 4f,
                fat = targetCals * 0.25f / 9f
            )
        } else {
            NutritionGoals(2500f, 187.5f, 312.5f, 83.3f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionGoals(2500f, 187.5f, 312.5f, 83.3f))

    init {
        syncWithServer()
    }

    private fun syncWithServer() {
        viewModelScope.launch {
            try {
                // Sync Profile
                val profileRes = api.getProfile()
                if (profileRes.isSuccessful) {
                    profileRes.body()?.let { dto ->
                        dao.saveUserProfile(UserProfile(
                            name = dto.name,
                            age = dto.age,
                            weight = dto.weight,
                            height = dto.height,
                            activityLevel = dto.activityLevel,
                            goal = dto.goal
                        ))
                    }
                }

                // Sync Meals
                val mealsRes = api.getMeals()
                if (mealsRes.isSuccessful) {
                    mealsRes.body()?.forEach { dto ->
                        // Basic local sync logic: only insert if not already present or replace all
                        // In a real app, we'd use better sync markers
                        dao.insertMealLog(MealLog(
                            foodName = dto.foodName,
                            calories = dto.calories,
                            protein = dto.protein,
                            carbs = dto.carbs,
                            fat = dto.fat
                        ))
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteMeal(meal: MealLog) {
        viewModelScope.launch {
            dao.deleteMealLog(meal)
            // Also delete from server if it has an external ID
        }
    }

    fun saveManualMeal(name: String, cals: Float, p: Float, c: Float, f: Float) {
        viewModelScope.launch {
            val meal = MealLog(
                foodName = name,
                calories = cals,
                protein = p,
                carbs = c,
                fat = f
            )
            dao.insertMealLog(meal)
            
            // Sync to server
            try {
                api.logMeal(MealDto(
                    foodName = name,
                    calories = cals,
                    protein = p,
                    carbs = c,
                    fat = f
                ))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

data class NutritionStats(
    val calories: Float = 0f,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f
)

data class NutritionGoals(
    val calories: Float,
    val protein: Float,
    val carbs: Float,
    val fat: Float
)
