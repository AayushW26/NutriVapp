package com.example.nutrivision.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrivision.data.local.NutriDatabase
import com.example.nutrivision.data.local.entities.MealLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.*

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = NutriDatabase.getDatabase(application).nutriDao()

    val historyEntries: StateFlow<List<HistoryGroup>> = dao.getAllMealLogs()
        .map { logs ->
            logs.groupBy { log ->
                SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date(log.timestamp))
            }.map { (date, mealLogs) ->
                HistoryGroup(
                    date = date,
                    meals = mealLogs,
                    totalCalories = mealLogs.sumOf { it.calories.toDouble() }.toFloat()
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyStats: StateFlow<List<DailyTotal>> = dao.getAllMealLogs()
        .map { logs ->
            val last7Days = (0..6).map { i ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -i)
                val dateStr = SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time)
                val startOfDay = cal.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val endOfDay = startOfDay + 86400000L
                
                val dayCalories = logs.filter { it.timestamp in startOfDay until endOfDay }
                    .sumOf { it.calories.toDouble() }.toFloat()
                
                DailyTotal(dateStr, dayCalories)
            }.reversed()
            last7Days
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

data class HistoryGroup(
    val date: String,
    val meals: List<MealLog>,
    val totalCalories: Float
)

data class DailyTotal(
    val day: String,
    val calories: Float
)
