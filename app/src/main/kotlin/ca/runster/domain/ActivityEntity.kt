package ca.runster.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.datetime.Instant

@Serializable
data class RunActivity(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val source: ActivitySource = ActivitySource.STRAVA,
    @SerialName("start_time_utc")
    val startTimeUtc: Instant,
    @SerialName("distance_km")
    val distanceKm: Double,
    @SerialName("moving_time_min")
    val movingTimeMin: Int
)
