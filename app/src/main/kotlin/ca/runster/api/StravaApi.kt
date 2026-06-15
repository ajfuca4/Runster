package ca.runster

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import android.util.Log
import ca.runster.BuildConfig.*


//handles all strava api communication
object StravaApi {

    private const val CLIENT_ID = STRAVA_CLIENT_ID
    private const val CLIENT_SECRET = STRAVA_CLIENT_SECRET
    private const val REDIRECT_URI = "runster://strava-callback"

    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    data class StravaAthlete(
        val id: Long,
        val username: String? = null,
        val firstname: String? = null,
        val lastname: String? = null
    )

    @Serializable
    data class StravaTokenResponse(
        @SerialName("access_token") val accessToken: String,
        @SerialName("refresh_token") val refreshToken: String,
        @SerialName("expires_at") val expiresAt: Long,
        @SerialName("expires_in") val expiresIn: Long,
        @SerialName("token_type") val tokenType: String,
        val athlete: StravaAthlete? = null
    )

    @Serializable
    data class StravaActivity(
        val id: Long,
        val name: String,
        val distance: Double? = null,
        @SerialName("moving_time") val movingTime: Int? = null,
        @SerialName("elapsed_time") val elapsedTime: Int? = null,
        val type: String? = null,
        @SerialName("start_date") val startDate: String? = null
    )

    //exchanges the oauth code for an access token from strava
    suspend fun exchangeCodeForToken(code: String): StravaTokenResponse =
        withContext(Dispatchers.IO) {

            val body = FormBody.Builder()
                .add("client_id", CLIENT_ID)
                .add("client_secret", CLIENT_SECRET)
                .add("code", code)
                .add("grant_type", "authorization_code")
                .add("redirect_uri", REDIRECT_URI)
                .build()

            val request = Request.Builder()
                .url("https://www.strava.com/oauth/token")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body()?.string()

                if (!response.isSuccessful) {
                    Log.e(
                        "StravaApi",
                        "Token exchange failed. code=${response.code()}, body=$bodyString"
                    )
                    throw Exception("Token exchange failed: HTTP ${response.code()}")
                }

                val jsonStr = bodyString ?: throw Exception("Empty response")
                json.decodeFromString<StravaTokenResponse>(jsonStr)
            }
        }


    // fetches user's recent activities from strava api
    suspend fun getActivities(
        accessToken: String,
        page: Int = 1,
        perPage: Int = 30
    ): List<StravaActivity> = withContext(Dispatchers.IO) {

        val url = "https://www.strava.com/api/v3/athlete/activities?per_page=$perPage&page=$page"

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $accessToken")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("Failed to fetch activities")

            val jsonStr = response.body()?.string() ?: throw Exception("Empty response")
            json.decodeFromString<List<StravaActivity>>(jsonStr)
        }
    }

    suspend fun refreshAccessToken(refreshToken: String): StravaTokenResponse =
        withContext(Dispatchers.IO) {
            val body = FormBody.Builder()
                .add("client_id", CLIENT_ID)
                .add("client_secret", CLIENT_SECRET)
                .add("grant_type", "refresh_token")
                .add("refresh_token", refreshToken)
                .build()

            val request = Request.Builder()
                .url("https://www.strava.com/oauth/token")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body()?.string()
                if (!response.isSuccessful) {
                    Log.e(
                        "StravaApi",
                        "Token refresh failed. code=${response.code()}, body=$bodyString"
                    )
                    throw Exception("Token refresh failed: HTTP ${response.code()}")
                }
                val jsonStr = bodyString ?: throw Exception("Empty response")
                json.decodeFromString<StravaTokenResponse>(jsonStr)
            }
        }
}