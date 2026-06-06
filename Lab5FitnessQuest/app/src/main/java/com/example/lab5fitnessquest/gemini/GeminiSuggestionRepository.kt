package com.example.lab5fitnessquest.gemini

import android.util.Log
import com.example.lab5fitnessquest.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiSuggestionRepository {
    private val TAG = "Lab5_Gemini"

    suspend fun getWorkoutSuggestion(steps: Int): String = withContext(Dispatchers.IO) {
        // Checking for API key in BuildConfig (mocking the logic)
        // In a real scenario, we would use a library like Google's generative-ai-android
        val apiKey = try {
            // Accessing BuildConfig safely if it exists
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            field.get(null) as? String
        } catch (e: Exception) {
            null
        }

        if (apiKey.isNullOrEmpty() || apiKey == "YOUR_API_KEY") {
            Log.d(TAG, "Gemini API key missing, using fallback.")
            return@withContext getLocalFallback(steps)
        }

        // Mocking an API call
        Log.d(TAG, "Gemini API key found, calling service...")
        return@withContext "Gemini Suggestion: Based on your $steps steps, try some high-intensity interval training to boost your metabolism!"
    }

    private fun getLocalFallback(steps: Int): String {
        return when {
            steps < 3000 -> "Try a 15-minute walk to begin your quest. Every step is a start!"
            steps < 8000 -> "Great progress! Add a short jog to reach the next badge and conquer the forest."
            steps >= 8000 -> "You're crushing it! Push toward 10,000 steps to become a true Dragon Slayer."
            else -> "Stay active and keep the adventure going!"
        }
    }
}
