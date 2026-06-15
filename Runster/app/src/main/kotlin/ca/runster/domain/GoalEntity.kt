package ca.runster.domain

import java.time.LocalDate

data class WeeklyGoal(
    val userId: String,
    val weekStart: LocalDate,
    val targetKm: Double,
    val completedKm: Double,
    val status: GoalStatus
)
