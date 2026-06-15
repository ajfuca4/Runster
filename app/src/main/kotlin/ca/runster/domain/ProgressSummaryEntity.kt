package ca.runster.domain

import kotlinx.datetime.LocalDate

data class ProgressSummary(
    val userId: String,
    val weekStart: LocalDate,
    val totalKm: Double,
    val goal: WeeklyGoal,
    val streak: Streak,
    val level: Int,
    val xp: Int,
    val mood: AvatarMood
)
