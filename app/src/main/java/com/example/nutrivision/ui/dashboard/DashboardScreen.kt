package com.example.nutrivision.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutrivision.data.local.entities.MealLog
import com.example.nutrivision.ui.components.CalorieDonutChart
import com.example.nutrivision.ui.components.MealTimelineItem
import com.example.nutrivision.ui.components.PremiumInteraction
import com.example.nutrivision.ui.theme.tokens.PremiumGradients

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToScore: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val nutritionStats by viewModel.nutritionStats.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val todayMeals by viewModel.todayMeals.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(PremiumGradients.Dashboard)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                DashboardHero(
                    currentCals = nutritionStats.calories.toInt(),
                    targetCals = goals.calories.toInt(),
                    onProfileClick = onNavigateToProfile,
                    onScoreClick = onNavigateToScore
                )
            }

            item {
                MacroBreakdownSection(stats = nutritionStats, goals = goals)
            }

            item {
                DailyMessageCard()
            }

            item {
                HistoryPreviewHeader(onSeeAll = onNavigateToHistory)
            }

            if (todayMeals.isEmpty()) {
                item { EmptyPreview() }
            } else {
                items(todayMeals.take(3)) { meal ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        MealTimelineItem(meal = meal, onDelete = {})
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardHero(currentCals: Int, targetCals: Int, onProfileClick: () -> Unit, onScoreClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "NutriVision",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            IconButton(onClick = onProfileClick) {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        PremiumInteraction(onClick = onScoreClick) {
            CalorieDonutChart(current = currentCals, target = targetCals)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun MacroBreakdownSection(stats: NutritionStats, goals: NutritionGoals) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Macros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            MacroProgressLine("Carbs", stats.carbs, goals.carbs, Color(0xFFFFA726)) // Orange
            Spacer(modifier = Modifier.height(12.dp))
            MacroProgressLine("Protein", stats.protein, goals.protein, Color(0xFF42A5F5)) // Blue
            Spacer(modifier = Modifier.height(12.dp))
            MacroProgressLine("Fat", stats.fat, goals.fat, Color(0xFFEF5350)) // Red
        }
    }
}

@Composable
fun MacroProgressLine(label: String, current: Float, goal: Float, color: Color) {
    val progress = (current / goal).coerceIn(0f, 1f)
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Text("${current.toInt()} / ${goal.toInt()} g", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.1f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun DailyMessageCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "You're on track today! Your protein intake is perfect. 🥗",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF2E7D32)
            )
        }
    }
}

@Composable
fun HistoryPreviewHeader(onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Recent Meals", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        TextButton(onClick = onSeeAll) {
            Text("See All", color = Color.White.copy(alpha = 0.8f))
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun EmptyPreview() {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text("No meals logged today", color = Color.White.copy(alpha = 0.6f))
    }
}
