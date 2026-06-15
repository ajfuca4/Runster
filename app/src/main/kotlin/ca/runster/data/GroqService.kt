package ca.runster.data

import ca.runster.BuildConfig
import ca.runster.domain.GameState
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// groq api message format
@Serializable
data class GroqMessage(
    val role: String,
    val content: String
)

@Serializable
data class GroqRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val temperature: Double = 0.9,
    val max_tokens: Int = 100
)

@Serializable
data class GroqChoice(
    val message: GroqMessage,
    val finish_reason: String
)

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice>? = null,
    val error: GroqError? = null
)

@Serializable
data class GroqError(
    val message: String? = null,
    val type: String? = null
)

class GroqService {
    // uses groq api to generate AI messages for the runster monster
    private val apiKey = BuildConfig.GROQ_API_KEY
    private val apiUrl = "https://api.groq.com/openai/v1/chat/completions"
    
    suspend fun generateRunsterMessage(gameState: GameState): String? {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = buildPrompt(gameState)
                val request = GroqRequest(
                    model = "llama-3.1-8b-instant",
                    messages = listOf(
                        GroqMessage(
                            role = "system",
                            content = "You are an encouraging, supportive, and friendly running companion monster. Keep responses to exactly 2 SHORT sentences max (under 100 characters total). Be positive, motivating, and uplifting."
                        ),
                        GroqMessage(
                            role = "user",
                            content = prompt
                        )
                    ),
                    temperature = 0.9,
                    max_tokens = 60
                )
                
                val json = Json { 
                    ignoreUnknownKeys = true
                    isLenient = true
                }
                val requestBody = json.encodeToString(request)
                
                Log.d("GroqService", "Making request to Groq API")
                Log.d("GroqService", "API Key present: ${apiKey.isNotEmpty()}")
                Log.d("GroqService", "Request body length: ${requestBody.length}")
                
                val url = URL(apiUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Authorization", "Bearer $apiKey")
                connection.setRequestProperty("Content-Type", "application/json")
                connection.doOutput = true
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                
                connection.outputStream.use { it.write(requestBody.toByteArray()) }
                
                val responseCode = connection.responseCode
                Log.d("GroqService", "Response code: $responseCode")
                
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("GroqService", "Response body: $responseBody")
                    
                    try {
                        val response = json.decodeFromString<GroqResponse>(responseBody)
                        
                        // Check for API errors
                        if (response.error != null) {
                            Log.e("GroqService", "API returned error: ${response.error.message}")
                            return@withContext null
                        }
                        
                        val message = response.choices?.firstOrNull()?.message?.content?.trim()
                        if (message != null && message.isNotEmpty()) {
                            Log.d("GroqService", "Generated message: $message")
                            return@withContext message
                        } else {
                            Log.e("GroqService", "No message content in response")
                            return@withContext null
                        }
                    } catch (e: Exception) {
                        Log.e("GroqService", "Error parsing response: ${e.message}", e)
                        Log.e("GroqService", "Response was: $responseBody")
                        return@withContext null
                    }
                } else {
                    // Try to read error response
                    val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                    Log.e("GroqService", "API error. Code: $responseCode, Body: $errorBody")
                    return@withContext null
                }
            } catch (e: Exception) {
                Log.e("GroqService", "Exception in generateRunsterMessage: ${e.message}", e)
                null
            }
        }
    }
    
    //builds the prompt that gets sent to the llm
    private fun buildPrompt(gameState: GameState): String {
        val sb = StringBuilder()
        sb.append("Generate an encouraging, supportive, and friendly message based on this user's running stats:\n\n")
        
        sb.append("User's name: ${gameState.displayName}\n")
        sb.append("Level: ${gameState.level}, XP: ${gameState.xp}/${gameState.xpToNextLevel}\n")
        sb.append("Happiness: ${gameState.happiness.toInt()}/${gameState.maxHappiness}, Energy: ${gameState.energy}/100\n")
        sb.append("Mood: ${gameState.mood}\n")
        sb.append("Weekly Progress: ${String.format("%.1f", gameState.weeklyProgressKm)}/${String.format("%.1f", gameState.weeklyGoalKm)} km (${(gameState.weeklyProgressPercentage * 100).toInt()}%)\n")
        sb.append("Runs this week: ${gameState.runsThisWeek}\n")
        sb.append("Km today: ${String.format("%.1f", gameState.kmToday)}\n")
        sb.append("Active challenges: ${gameState.activeChallengesCount}\n")
        sb.append("Achievements: ${gameState.achievementsUnlocked}/${gameState.totalAchievements}\n\n")
        
        // Add context hints
        when {
            gameState.isWeeklyGoalAchieved -> sb.append("They completed their weekly goal. ")
            gameState.isWeeklyGoalOnTrack -> sb.append("They're on track for their weekly goal. ")
            else -> sb.append("They're behind on their weekly goal. ")
        }
        
        when {
            gameState.runsThisWeek == 0 -> sb.append("They haven't run at all this week. ")
            gameState.runsThisWeek < 3 -> sb.append("They've only run ${gameState.runsThisWeek} time(s) this week. ")
            else -> sb.append("They've run ${gameState.runsThisWeek} times this week. ")
        }
        
        when {
            gameState.kmToday == 0f -> sb.append("No runs today. ")
            else -> sb.append("They ran ${String.format("%.1f", gameState.kmToday)} km today. ")
        }
        
        when {
            gameState.happiness < 30 -> sb.append("Their monster is very unhappy. ")
            gameState.happiness < 50 -> sb.append("Their monster is feeling down. ")
            gameState.happiness >= 70 -> sb.append("Their monster is pretty happy. ")
        }
        
        when {
            gameState.activeChallengesCount > 0 -> sb.append("They have ${gameState.activeChallengesCount} active challenge(s). ")
        }
        
        sb.append("\n\nGenerate an encouraging, supportive, and friendly 2-sentence message addressing the user by name (${gameState.displayName}). Keep it under 100 characters total.")
        
        return sb.toString()
    }
}

