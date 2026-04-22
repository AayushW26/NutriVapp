package com.example.nutrivision.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.nutrivision.ui.theme.tokens.PremiumGradients

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    var currentStep by remember { mutableIntStateOf(0) }
    
    val steps = listOf(
        OnboardingStep(
            title = "Scan Your Food",
            description = "Point your camera at any meal to instantly identify nutrition facts.",
            lottieRaw = "https://assets9.lottiefiles.com/packages/lf20_5njp3v6v.json" // Placeholder URL
        ),
        OnboardingStep(
            title = "Track Your Goals",
            description = "Set your personal health targets and watch your progress in real-time.",
            lottieRaw = "https://assets2.lottiefiles.com/private_files/lf30_8scfgyal.json"
        ),
        OnboardingStep(
            title = "AI Nutritional Coach",
            description = "Get personalized advice powered by Gemini AI to optimize your diet.",
            lottieRaw = "https://assets10.lottiefiles.com/packages/lf20_at680p9v.json"
        )
    )

    Box(modifier = Modifier.fillMaxSize().background(PremiumGradients.Dashboard)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                },
                label = "StepTransition"
            ) { stepIdx ->
                StepContent(steps[stepIdx])
            }

            Spacer(modifier = Modifier.height(48.dp))

            StepIndicator(totalSteps = steps.size, currentStep = currentStep)

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    if (currentStep < steps.size - 1) currentStep++ else onComplete()
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    if (currentStep == steps.size - 1) "GET STARTED" else "CONTINUE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
fun StepContent(step: OnboardingStep) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Placeholder for Lottie (requires raw resource or composition from URL)
        Box(modifier = Modifier.size(300.dp), contentAlignment = Alignment.Center) {
            Text("📽️", fontSize = 100.sp) // Fallback for now
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = step.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = step.description,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun StepIndicator(totalSteps: Int, currentStep: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(totalSteps) { i ->
            val width by animateDpAsState(if (i == currentStep) 32.dp else 8.dp, label = "Width")
            Box(
                modifier = Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(if (i == currentStep) MaterialTheme.colorScheme.primary else Color.LightGray)
            )
        }
    }
}

data class OnboardingStep(
    val title: String,
    val description: String,
    val lottieRaw: String
)
