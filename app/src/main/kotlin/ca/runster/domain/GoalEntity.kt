package ca.runster.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.datetime.LocalDate

@Serializable
data class WeeklyGoal(
    @SerialName("user_id")
    val userId: String,
    @SerialName("week_start")
    val weekStart: LocalDate,
    @SerialName("target_km")
    val targetKm: Double,
    @SerialName("completed_km")
    val completedKm: Double,
    val status: GoalStatus
)
