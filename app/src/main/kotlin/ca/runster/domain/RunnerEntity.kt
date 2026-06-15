package ca.runster.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Runner(
    val id: String,
    @SerialName("display_name")
    val displayName: String,
    @SerialName("strava_athlete_id")
    val stravaAthleteId: Long? = null,
    @SerialName("weekly_goal_km")
    val weeklyGoalKm: Double = 10.0,
    @SerialName("password_hash")
    val passwordHash: String? = null,
    @SerialName("password_salt")
    val passwordSalt: String? = null
)

