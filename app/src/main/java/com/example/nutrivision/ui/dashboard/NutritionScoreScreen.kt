package com.example.nutrivision.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutrivision.ui.theme.tokens.PremiumGradients

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScoreScreen(onBack: () -> Unit, onLogMeal: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(PremiumGradients.Dashboard)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Nutrition Score", fontWeight = FontWeight.Bold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    ScoreDisplay(62.7f)
                }

                item {
                    TimeFilterRow()
                }

                item {
                    WeeklyBarGraph()
                }

                item {
                    Button(
                        onClick = onLogMeal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log New Meal", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }

                item {
                    MinimalFoodIllustration()
                }
            }
        }
    }
}

@Composable
fun ScoreDisplay(score: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 80.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        )
        Text(
            "Overall Health Score",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun TimeFilterRow() {
    val filters = listOf("1D", "1W", "1M", "1Y")
    var selected by remember { mutableStateOf("1W") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        filters.forEach { filter ->
            val isSelected = filter == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color.White else Color.Transparent)
                    .padding(horizontal = 12.dp)
                    .align(Alignment.CenterVertically),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    filter,
                    color = if (isSelected) Color(0xFF0D2310) else Color.White,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun WeeklyBarGraph() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Weekly Activity", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val heights = listOf(0.4f, 0.7f, 0.9f, 0.5f, 0.8f, 0.6f, 0.3f)
                heights.forEach { h ->
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .fillMaxHeight(h)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(Color(0xFF8DAA7F))
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val days = listOf("M", "T", "W", "T", "F", "S", "S")
                days.forEach { d ->
                    Text(d, style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.width(30.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun MinimalFoodIllustration() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(60.dp))
        Spacer(modifier = Modifier.width(32.dp))
        Icon(Icons.Rounded.Eco, contentDescription = null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(60.dp))
        Spacer(modifier = Modifier.width(32.dp))
        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(60.dp))
    }
}
