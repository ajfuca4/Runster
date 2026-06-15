package ca.runster.domain

import kotlinx.datetime.LocalDate


//snapshot of all game state for ai message generation
data class GameState(
    val level: Int,
    val xp: Int,
    val xpToNextLevel: Int,
    val happiness: Float,
    val maxHappiness: Int,
    val energy: Int,
    val mood: AvatarMood,
    val weeklyProgressKm: Double,
    val weeklyGoalKm: Double,
    val runsThisWeek: Int,
    val kmToday: Float,
    val activeChallengesCount: Int,
    val achievementsUnlocked: Int,
    val totalAchievements: Int,
    val displayName: String = "Runner"
) {
    // computed properties for progress checks
    val weeklyProgressPercentage: Double
        get() = if (weeklyGoalKm > 0) {
            (weeklyProgressKm / weeklyGoalKm).coerceIn(0.0, 1.0)
        } else {
            0.0
        }
    
    val isWeeklyGoalOnTrack: Boolean
        get() = weeklyProgressPercentage >= 0.7
    
    val isWeeklyGoalAchieved: Boolean
        get() = weeklyProgressPercentage >= 1.0
    
    val xpProgress: Float
        get() = if (xpToNextLevel > 0) {
            (xp.toFloat() / xpToNextLevel.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

