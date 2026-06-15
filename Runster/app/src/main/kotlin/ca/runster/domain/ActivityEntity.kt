package ca.runster.domain

import java.time.Instant

data class RunActivity(
    val id: String,
    val userId: String,
    val source: ActivitySource = ActivitySource.STRAVA,
    val startTimeUtc: Instant,
    val distanceKm: Double,
    val movingTimeMin: Int
)
