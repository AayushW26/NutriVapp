package com.example.nutrivision.ui.scanner

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrivision.data.local.NutriDatabase
import com.example.nutrivision.data.local.entities.MealLog
import com.example.nutrivision.service.FoodAnalysisResult
import com.example.nutrivision.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScannerViewModel(application: Application) : AndroidViewModel(application) {
    private val geminiService = GeminiService()
    private val dao = NutriDatabase.getDatabase(application).nutriDao()

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun analyzeImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Loading
            try {
                val result = geminiService.analyzeFoodImage(bitmap)
                _uiState.value = ScannerUiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = ScannerUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun saveMeal(result: FoodAnalysisResult) {
        viewModelScope.launch {
            val mealLog = MealLog(
                foodName = result.foodName,
                calories = result.calories,
                protein = result.protein,
                carbs = result.carbs,
                fat = result.fat
            )
            dao.insertMealLog(mealLog)
            _uiState.value = ScannerUiState.Idle
        }
    }

    fun reset() {
        _uiState.value = ScannerUiState.Idle
    }
}

sealed interface ScannerUiState {
    data object Idle : ScannerUiState
    data object Loading : ScannerUiState
    data class Success(val result: FoodAnalysisResult) : ScannerUiState
    data class Error(val message: String) : ScannerUiState
}
