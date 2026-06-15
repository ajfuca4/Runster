package ca.runster.domain

import java.time.LocalDate

internal class ProgressModel(
    private val activityModel: ActivityModel,
    private val goalModel: GoalModel,
    private val streakModel: StreakModel,
    private val avatarModel: AvatarModel,
    private val runnerModel: RunnerModel
) {
    fun recomputeAndGet(userId: String, weekStart: LocalDate): ProgressSummary {
        val target = (runnerModel.get(userId)?.weeklyGoalKm ?: 10.0).coerceAtLeast(0.0)
        goalModel.setTarget(userId, weekStart, target)
        val goal = goalModel.recompute(userId, weekStart, defaultTargetKm = target)
        val streak = streakModel.update(userId, weekStart)
        avatarModel.applyWeekly(userId, goal, 0f)
        val avatar = avatarModel.get(userId)

        val totalKm = activityModel.totalKmInWeek(userId, weekStart)
        return ProgressSummary(
            userId = userId,
            weekStart = weekStart,
            totalKm = totalKm,
            goal = goal,
            streak = streak,
            level = avatar.level,
            xp = avatar.xp,
            mood = avatar.mood
        )
    }
}
