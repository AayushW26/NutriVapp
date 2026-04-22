package com.example.nutrivision.ui.theme.tokens

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.nutrivision.ui.theme.*

object PremiumGradients {
    val Primary = Brush.verticalGradient(
        colors = listOf(PrimaryGreen, PrimaryTeal)
    )

    val Dashboard = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0D2310), // Dark Forest Green
            Color(0xFF8DAA7F), // Sage
            Color(0xFFE8F0E3)  // Light Sage
        )
    )
    
    val CalorieHero = Brush.horizontalGradient(
        colors = listOf(PrimaryGreen, SecondaryOrange)
    )
    
    val AICoach = Brush.horizontalGradient(
        colors = listOf(AICoachBlue, AICoachPurple)
    )
    
    val Protein = Brush.horizontalGradient(
        colors = listOf(ProteinBlue.copy(alpha = 0.8f), ProteinBlue)
    )
    
    val Carbs = Brush.horizontalGradient(
        colors = listOf(CarbsOrange.copy(alpha = 0.8f), CarbsOrange)
    )
    
    val Fat = Brush.horizontalGradient(
        colors = listOf(FatRed.copy(alpha = 0.8f), FatRed)
    )

    val GlassEffect = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.3f),
            Color.White.copy(alpha = 0.1f)
        )
    )
    
    val ScrimOverlay = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
    )
}
