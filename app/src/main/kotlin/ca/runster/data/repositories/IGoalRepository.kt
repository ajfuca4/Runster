package ca.runster.data.repositories

import ca.runster.domain.WeeklyGoal
import kotlinx.datetime.LocalDate

interface IGoalRepository {
    suspend fun recomputeGoal(userId: String, weekStart: LocalDate, defaultTargetKm: Double = 10.0): WeeklyGoal
    suspend fun setGoalTarget(userId: String, weekStart: LocalDate, targetKm: Double)
    suspend fun getGoal(userId: String, weekStart: LocalDate): WeeklyGoal?
    suspend fun getAchievedGoalsCount(userId: String): Int
} 
