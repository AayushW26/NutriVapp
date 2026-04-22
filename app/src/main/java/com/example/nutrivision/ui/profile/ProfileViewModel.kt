package com.example.nutrivision.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrivision.data.local.NutriDatabase
import com.example.nutrivision.data.local.entities.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = NutriDatabase.getDatabase(application).nutriDao()

    val userProfile: StateFlow<UserProfile?> = dao.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userProfile.collect { profile ->
                profile?.let {
                    _uiState.value = ProfileUiState(
                        name = it.name,
                        age = it.age.toString(),
                        weight = it.weight.toString(),
                        height = it.height.toString(),
                        activityLevel = it.activityLevel,
                        goal = it.goal
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun onAgeChange(age: String) {
        _uiState.value = _uiState.value.copy(age = age)
    }

    fun onWeightChange(weight: String) {
        _uiState.value = _uiState.value.copy(weight = weight)
    }

    fun onHeightChange(height: String) {
        _uiState.value = _uiState.value.copy(height = height)
    }

    fun onActivityLevelChange(level: String) {
        _uiState.value = _uiState.value.copy(activityLevel = level)
    }

    fun onGoalChange(goal: String) {
        _uiState.value = _uiState.value.copy(goal = goal)
    }

    fun saveProfile() {
        val state = _uiState.value
        val profile = UserProfile(
            name = state.name,
            age = state.age.toIntOrNull() ?: 0,
            weight = state.weight.toFloatOrNull() ?: 0f,
            height = state.height.toFloatOrNull() ?: 0f,
            activityLevel = state.activityLevel,
            goal = state.goal
        )
        viewModelScope.launch {
            dao.saveUserProfile(profile)
        }
    }
}

data class ProfileUiState(
    val name: String = "",
    val age: String = "",
    val weight: String = "",
    val height: String = "",
    val activityLevel: String = "Sedentary",
    val goal: String = "Maintain Weight"
) {
    val bmi: Float
        get() {
            val w = weight.replace("kg", "").trim().toFloatOrNull() ?: 0f
            val h = height.replace("cm", "").trim().toFloatOrNull() ?: 0f
            return if (h > 0) w / ((h / 100) * (h / 100)) else 0f
        }

    val bmiCategory: String
        get() = when {
            bmi <= 0 -> "N/A"
            bmi < 18.5 -> "Underweight"
            bmi < 25 -> "Normal weight"
            bmi < 30 -> "Overweight"
            else -> "Obesity"
        }
}
