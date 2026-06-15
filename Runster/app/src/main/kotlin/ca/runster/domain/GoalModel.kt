package ca.runster.domain

import kotlin.math.max
import java.time.LocalDate
import kotlin.collections.get
import kotlin.compareTo
import kotlin.text.set

internal class GoalModel(
    private val activityModel: ActivityModel
) {
    private val goals: MutableMap<Pair<String, LocalDate>, WeeklyGoal> = mutableMapOf()

    fun recompute(userId: String, weekStart: LocalDate, defaultTargetKm: Double = 10.0): WeeklyGoal {
        require(defaultTargetKm >= 0.0) { "defaultTargetKm cannot be negative" }
        val key = userId to weekStart
        val target = goals[key]?.targetKm ?: defaultTargetKm
        val completed = activityModel.totalKmInWeek(userId, weekStart)
        val status = when {
            completed >= target -> GoalStatus.ACHIEVED
            completed >= 0.7 * target -> GoalStatus.ON_TRACK
            else -> GoalStatus.BEHIND
        }
        val updated = WeeklyGoal(userId, weekStart, targetKm = max(0.0, target), completedKm = completed, status = status)
        goals[key] = updated
        return updated
    }

    fun setTarget(userId: String, weekStart: LocalDate, targetKm: Double) {

        val current = goals[userId to weekStart]
        goals[userId to weekStart] = (current ?: WeeklyGoal(userId, weekStart, 0.01, 0.0, GoalStatus.BEHIND))
            .copy(targetKm = targetKm.coerceAtLeast(0.01))
    }

    fun get(userId: String, weekStart: LocalDate): WeeklyGoal? = goals[userId to weekStart]
}
