package ca.runster.domain

import kotlinx.datetime.LocalDate


internal class ProgressModel(
    private val activityModel: ActivityModel,
    private val goalModel: GoalModel,
    private val streakModel: StreakModel,
    private val avatarModel: AvatarModel
) {

    fun recomputeAndGet(
        userId: String,
        weekStart: LocalDate,
        activities: List<RunActivity>,
        currentRunner: Runner?,
        existingGoal: WeeklyGoal?,
        existingStreak: Streak?,
        currentAvatar: Avatar
    ): ProgressSummary {
        val target = (currentRunner?.weeklyGoalKm ?: 10.0).coerceAtLeast(0.0)
        val completedKm = activityModel.totalKmInWeek(activities, userId, weekStart)
        val updatedGoal = goalModel.recomputeGoal(existingGoal, userId, weekStart, completedKm, target)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)
        val updatedStreak = streakModel.computeStreak(existingStreak, runs, userId)
        val updatedAvatar = avatarModel.applyWeeklyProgress(currentAvatar, updatedGoal, 0f)

        
        val totalKm = completedKm
        return ProgressSummary(
            userId = userId,
            weekStart = weekStart,
            totalKm = totalKm,
            goal = updatedGoal,
            streak = updatedStreak,
            level = updatedAvatar.level,
            xp = updatedAvatar.xp,
            mood = updatedAvatar.mood
        )
    }
}
