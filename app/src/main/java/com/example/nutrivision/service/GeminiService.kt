package com.example.nutrivision.service

import android.graphics.Bitmap
import com.example.nutrivision.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class GeminiService {
    private val generativeModel: GenerativeModel? = try {
        if (BuildConfig.GEMINI_API_KEY.isNotEmpty() && BuildConfig.GEMINI_API_KEY != "null") {
            GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = BuildConfig.GEMINI_API_KEY
            )
        } else null
    } catch (e: Exception) {
        null
    }

    private val apiErrorMessage = "AI service currently unavailable. Please check your Gemini API key in local.properties."

    suspend fun analyzeFoodImage(bitmap: Bitmap): FoodAnalysisResult = withContext(Dispatchers.IO) {
        val model = generativeModel ?: throw Exception(apiErrorMessage)
        
        val inputContent = content {
            image(bitmap)
            text("""
                Identify the food item in this image and provide its nutritional information.
                Respond strictly in JSON format with the following keys:
                "foodName" (string),
                "calories" (number),
                "protein" (number, in grams),
                "carbs" (number, in grams),
                "fat" (number, in grams),
                "description" (string, brief)
            """.trimIndent())
        }

        try {
            val response = model.generateContent(inputContent)
            val text = response.text ?: throw Exception("No response from Gemini")
            val json = JSONObject(text.substringAfter("{").substringBeforeLast("}") + "}")
            
            FoodAnalysisResult(
                foodName = json.getString("foodName"),
                calories = json.getDouble("calories").toFloat(),
                protein = json.getDouble("protein").toFloat(),
                carbs = json.getDouble("carbs").toFloat(),
                fat = json.getDouble("fat").toFloat(),
                description = json.getString("description")
            )
        } catch (e: Exception) {
            throw Exception("Failed to analyze image. ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun getNutritionalAdvice(mealHistory: List<com.example.nutrivision.data.local.entities.MealLog>, userProfile: com.example.nutrivision.data.local.entities.UserProfile?): String = withContext(Dispatchers.IO) {
        val model = generativeModel ?: return@withContext apiErrorMessage

        val historyText = mealHistory.take(20).joinToString("\n") { 
            "${it.foodName}: ${it.calories}kcal, P:${it.protein}g, C:${it.carbs}g, F:${it.fat}g"
        }
        val profileText = userProfile?.let { 
            "User is ${it.age} years old, weight ${it.weight}kg, height ${it.height}cm, activity level ${it.activityLevel}, goal: ${it.goal}."
        } ?: "User profile is not fully set up."

        val prompt = """
            As a professional nutritionist AI, analyze the following meal history and user profile to provide 3 personalized, actionable dietary suggestions or improvements.
            
            Profile: $profileText
            
            Recent History:
            $historyText
            
            Keep the advice concise, encouraging, and focused on the user's goal. Use bullet points for the suggestions.
        """.trimIndent()

        try {
            val response = model.generateContent(prompt)
            response.text ?: "I couldn't generate advice at the moment. Try logging more meals!"
        } catch (e: Exception) {
            "Advice currently unavailable. ${e.localizedMessage ?: ""}"
        }
    }
}

data class FoodAnalysisResult(
    val foodName: String,
    val calories: Float,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val description: String
)
