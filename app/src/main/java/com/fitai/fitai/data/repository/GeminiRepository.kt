package com.fitai.fitai.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig

class GeminiRepository {

    // ── PASTE YOUR GEMINI API KEY HERE ──────────────────────────
    private val apiKey = "AIzaSyBdS3Z79cuZ32phja9LMyNqu9vcNwqdp10"
    // ────────────────────────────────────────────────────────────

    private val model = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = apiKey,
        generationConfig = generationConfig {
            temperature = 0.7f
            maxOutputTokens = 300
        }
    )

    suspend fun askCoach(
        userMessage: String,
        workoutContext: String = ""
    ): Result<String> {
        return try {
            if (apiKey == "PASTE_YOUR_KEY_HERE" || apiKey.isBlank()) {
                return Result.failure(Exception("Please add your Gemini API key in GeminiRepository.kt"))
            }
            val prompt = buildPrompt(userMessage, workoutContext)
            val response = model.generateContent(prompt)
            val text = response.text
            if (text.isNullOrBlank()) {
                Result.failure(Exception("Empty response from Gemini"))
            } else {
                Result.success(text)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildPrompt(userMessage: String, context: String): String {
        return buildString {
            appendLine("You are FitAI, a knowledgeable and encouraging personal fitness coach.")
            appendLine("Give practical, safe, and motivating advice. Keep responses under 150 words.")
            appendLine()
            if (context.isNotEmpty()) {
                appendLine("User's recent workouts:")
                appendLine(context)
                appendLine()
            }
            appendLine("User: $userMessage")
        }
    }
}