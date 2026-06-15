package ca.runster.domain

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class AchievementCategory {
    DISTANCE, RUNS, STREAK, SOCIAL, CHALLENGE, MONSTER, SPECIAL
}

enum class AchievementRequirementType {
    TOTAL_DISTANCE,
    TOTAL_RUNS,
    STREAK_DAYS,
    FRIENDS_COUNT,
    CHALLENGES_WON,
    CHALLENGES_COMPLETED,
    MONSTER_LEVEL,
    MONSTER_HAPPINESS,
    WEEKLY_GOAL_COMPLETED,
    SINGLE_RUN_DISTANCE,
    SINGLE_RUN_PACE
}

@Serializable
data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    @SerialName("icon_name")
    val iconName: String,
    val category: String,
    @SerialName("requirement_type")
    val requirementType: String,
    @SerialName("requirement_value")
    val requirementValue: Double,
    @SerialName("xp_reward")
    val xpReward: Int,
    @SerialName("sort_order")
    val sortOrder: Int
)

@Serializable
data class UserAchievement(
    @SerialName("user_id")
    val userId: String,
    @SerialName("achievement_id")
    val achievementId: String,
    @SerialName("unlocked_at")
    val unlockedAt: Instant
)

@Serializable
data class UserAchievementWithDetails(
    @SerialName("user_id")
    val userId: String,
    @SerialName("achievement_id")
    val achievementId: String,
    @SerialName("unlocked_at")
    val unlockedAt: Instant,
    val achievement: Achievement? = null
)

data class AchievementProgress(
    val achievement: Achievement,
    val isUnlocked: Boolean,
    val unlockedAt: Instant? = null,
    val currentProgress: Double = 0.0,
    val progressPercentage: Float = 0f
)

data class UserStats(
    val totalDistanceKm: Double = 0.0,
    val totalRuns: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val friendsCount: Int = 0,
    val challengesCompleted: Int = 0,
    val challengesWon: Int = 0,
    val monsterLevel: Int = 1,
    val monsterHappiness: Float = 100f,
    val weeklyGoalsCompleted: Int = 0,
    val longestSingleRunKm: Double = 0.0
)




