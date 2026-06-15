package ca.runster.data.dao

import ca.runster.domain.WeeklyGoal
import kotlinx.datetime.LocalDate

interface IGoalDao {
    suspend fun get(userId: String, weekStart: LocalDate): Result<WeeklyGoal?>
    suspend fun upsert(goal: WeeklyGoal): Result<Unit>
    suspend fun getAchievedCount(userId: String): Result<Int>
}
