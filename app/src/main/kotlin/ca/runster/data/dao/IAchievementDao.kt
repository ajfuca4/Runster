package ca.runster.data.dao

import ca.runster.domain.Achievement
import ca.runster.domain.UserAchievement

interface IAchievementDao {
    suspend fun getAllAchievements(): List<Achievement>
    suspend fun getAchievementById(id: String): Achievement?
    suspend fun getUserAchievements(userId: String): List<UserAchievement>
    suspend fun unlockAchievement(userId: String, achievementId: String): Boolean
    suspend fun isAchievementUnlocked(userId: String, achievementId: String): Boolean
    suspend fun getUnlockedCount(userId: String): Int
}




