package ca.runster.domain

data class Runner(
    val id: String,
    val displayName: String,
    val stravaAthleteId: Long? = null,
    val weeklyGoalKm: Double = 10.0
)

