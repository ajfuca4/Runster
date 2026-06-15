package ca.runster.data.repositories

import ca.runster.domain.Achievement
import ca.runster.domain.AchievementProgress
import ca.runster.domain.UserAchievement
import ca.runster.domain.UserStats

interface IAchievementRepository {
    suspend fun getAllAchievements(): List<Achievement>
    suspend fun getUserAchievements(userId: String): List<UserAchievement>
    suspend fun getAchievementProgress(userId: String, stats: UserStats): List<AchievementProgress>
    suspend fun unlockAchievement(userId: String, achievementId: String): Boolean
    suspend fun checkAndUnlockAchievements(userId: String, stats: UserStats): List<Achievement>
    suspend fun getUnlockedCount(userId: String): Int
    suspend fun getTotalCount(): Int
}




