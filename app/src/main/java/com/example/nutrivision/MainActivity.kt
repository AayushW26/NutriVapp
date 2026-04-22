package com.example.nutrivision

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nutrivision.navigation.NutriNavHost
import com.example.nutrivision.ui.theme.NutriVisionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriVisionTheme {
                NutriNavHost()
            }
        }
    }
}
