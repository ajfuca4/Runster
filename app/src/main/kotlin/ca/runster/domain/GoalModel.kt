package ca.runster.domain

import kotlin.math.max
import kotlinx.datetime.LocalDate


class GoalModel {
    //calculates weekly goal progress and status
    fun calculateStatus(completed: Double, target: Double): GoalStatus {
        return when {
            completed >= target -> GoalStatus.ACHIEVED
            completed >= 0.7 * target -> GoalStatus.ON_TRACK
            else -> GoalStatus.BEHIND
        }
    }
    fun createDefaultGoal(userId: String, weekStart: LocalDate): WeeklyGoal {
        return WeeklyGoal(userId, weekStart, 0.01, 0.0, GoalStatus.BEHIND)
    }

    fun recomputeGoal(
        existing: WeeklyGoal?,
        userId: String,
        weekStart: LocalDate,
        completedKm: Double,
        defaultTargetKm: Double
    ): WeeklyGoal {
        require(defaultTargetKm >= 0.0) { "defaultTargetKm cannot be negative" }
        val target = existing?.targetKm ?: defaultTargetKm
        val status = calculateStatus(completedKm, target)
        
        return WeeklyGoal(
            userId = userId,
            weekStart = weekStart,
            targetKm = max(0.0, target),
            completedKm = completedKm,
            status = status
        )
    }

    fun createOrUpdateGoal(
        existing: WeeklyGoal?,
        userId: String,
        weekStart: LocalDate,
        targetKm: Double
    ): WeeklyGoal {
        val current = existing ?: createDefaultGoal(userId, weekStart)
        return current.copy(targetKm = targetKm.coerceAtLeast(0.01))
    }
}
