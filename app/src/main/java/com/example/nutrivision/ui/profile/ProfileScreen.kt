package com.example.nutrivision.ui.profile

import android.view.HapticFeedbackConstants
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutrivision.ui.components.GlassCard
import com.example.nutrivision.ui.components.PremiumInteraction
import com.example.nutrivision.ui.theme.tokens.PremiumGradients

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onSaveSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val view = LocalView.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Black, letterSpacing = 1.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
                actions = {
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Profile Section
                ProfileHeaderSection(name = uiState.name)

                // BMI Section
                BmiPremiumCard(bmi = uiState.bmi, status = uiState.bmiCategory)

                // Metrics Grid
                MetricsGrid(
                    age = uiState.age,
                    weight = uiState.weight,
                    height = uiState.height,
                    onAgeChange = viewModel::onAgeChange,
                    onWeightChange = viewModel::onWeightChange,
                    onHeightChange = viewModel::onHeightChange
                )

                // Goal Section
                PremiumPreferenceSection(
                    title = "Strategy & Goals",
                    icon = Icons.Rounded.TrackChanges
                ) {
                    GoalChipSelection(
                        selected = uiState.goal,
                        onSelected = viewModel::onGoalChange
                    )
                }

                // Activity Level
                ActivityLevelSelection(
                    selected = uiState.activityLevel,
                    onSelected = viewModel::onActivityLevelChange
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.saveProfile()
                        onSaveSuccess()
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("UPDATE PROFILE", fontWeight = FontWeight.Bold)
                }
                
                OutlinedButton(
                    onClick = { /* Logout logic */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("LOG OUT", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileHeaderSection(name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(100.dp),
            shape = CircleShape,
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(4.dp, MaterialTheme.colorScheme.primaryContainer)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (name.isNotEmpty()) name.take(1).uppercase() else "U",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(name.ifEmpty { "New User" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text("Active member since Apr 2024", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}

@Composable
fun BmiPremiumCard(bmi: Float, status: String) {
    val color = when(status) {
        "Normal weight" -> MaterialTheme.colorScheme.primary
        "Underweight" -> Color(0xFF03A9F4)
        else -> Color(0xFFFF9800)
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                CircularProgressIndicator(
                    progress = { (bmi / 40f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxSize(),
                    color = color,
                    strokeWidth = 8.dp,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    trackColor = color.copy(alpha = 0.1f)
                )
                Text(
                    text = String.format("%.1f", bmi),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = color
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text("BMI Score", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Text(status, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Target: 18.5 - 24.9", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
            }
        }
    }
}

@Composable
fun MetricsGrid(
    age: String, weight: String, height: String,
    onAgeChange: (String) -> Unit, onWeightChange: (String) -> Unit, onHeightChange: (String) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricItem(label = "Age", value = age, icon = Icons.Rounded.Cake, modifier = Modifier.weight(1f), onValueChange = onAgeChange)
        MetricItem(label = "Weight", value = "$weight kg", icon = Icons.Rounded.MonitorWeight, modifier = Modifier.weight(1.2f), onValueChange = onWeightChange)
        MetricItem(label = "Height", value = "$height cm", icon = Icons.Rounded.Height, modifier = Modifier.weight(1.2f), onValueChange = onHeightChange)
    }
}

@Composable
fun MetricItem(label: String, value: String, icon: ImageVector, modifier: Modifier, onValueChange: (String) -> Unit) {
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}

@Composable
fun PremiumPreferenceSection(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

@Composable
fun GoalChipSelection(selected: String, onSelected: (String) -> Unit) {
    val goals = listOf("Lose Weight", "Maintain Weight", "Gain Weight")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        goals.forEach { goal ->
            val isSelected = goal == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelected(goal) },
                label = { Text(goal) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                ),
                border = null,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
fun ActivityLevelSelection(selected: String, onSelected: (String) -> Unit) {
    PremiumPreferenceSection(title = "Activity Intensity", icon = Icons.Rounded.DirectionsRun) {
        val levels = listOf("Sedentary", "Light", "Moderate", "High")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            levels.forEach { level ->
                val isSelected = selected.contains(level, true)
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelected(level) },
                    label = { Text(level) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}
