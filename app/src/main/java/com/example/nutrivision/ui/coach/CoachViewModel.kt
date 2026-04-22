package com.example.nutrivision.ui.coach

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrivision.data.local.NutriDatabase
import com.example.nutrivision.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CoachViewModel(application: Application) : AndroidViewModel(application) {
    private val geminiService = GeminiService()
    private val dao = NutriDatabase.getDatabase(application).nutriDao()

    private val _advice = MutableStateFlow<CoachUiState>(CoachUiState.Loading)
    val advice: StateFlow<CoachUiState> = _advice.asStateFlow()

    init {
        generateAdvice()
    }

    fun generateAdvice() {
        viewModelScope.launch {
            _advice.value = CoachUiState.Loading
            try {
                val profile = dao.getUserProfile().first()
                val history = dao.getAllMealLogs().first()
                val result = geminiService.getNutritionalAdvice(history, profile)
                _advice.value = CoachUiState.Success(result)
            } catch (e: Exception) {
                _advice.value = CoachUiState.Error(e.message ?: "Failed to get advice")
            }
        }
    }
}

sealed interface CoachUiState {
    data object Loading : CoachUiState
    data class Success(val message: String) : CoachUiState
    data class Error(val error: String) : CoachUiState
}
