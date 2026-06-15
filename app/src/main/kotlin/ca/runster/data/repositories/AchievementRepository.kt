package ca.runster.data.repositories

import ca.runster.data.dao.AchievementDao
import ca.runster.data.dao.IAchievementDao
import ca.runster.domain.Achievement
import ca.runster.domain.AchievementProgress
import ca.runster.domain.AchievementRequirementType
import ca.runster.domain.UserAchievement
import ca.runster.domain.UserStats

class AchievementRepository(
    private val achievementDao: IAchievementDao = AchievementDao()
) : IAchievementRepository {

    override suspend fun getAllAchievements(): List<Achievement> {
        return achievementDao.getAllAchievements()
    }

    override suspend fun getUserAchievements(userId: String): List<UserAchievement> {
        return achievementDao.getUserAchievements(userId)
    }

    override suspend fun getAchievementProgress(userId: String, stats: UserStats): List<AchievementProgress> {
        val allAchievements = achievementDao.getAllAchievements()
        val userAchievements = achievementDao.getUserAchievements(userId)
        val unlockedMap = userAchievements.associateBy { it.achievementId }

        return allAchievements.map { achievement ->
            val userAchievement = unlockedMap[achievement.id]
            val isUnlocked = userAchievement != null
            val currentProgress = calculateCurrentProgress(achievement, stats)
            val progressPercentage = (currentProgress / achievement.requirementValue).coerceIn(0.0, 1.0).toFloat()

            AchievementProgress(
                achievement = achievement,
                isUnlocked = isUnlocked,
                unlockedAt = userAchievement?.unlockedAt,
                currentProgress = currentProgress,
                progressPercentage = progressPercentage
            )
        }
    }

    override suspend fun unlockAchievement(userId: String, achievementId: String): Boolean {
        return achievementDao.unlockAchievement(userId, achievementId)
    }

    override suspend fun checkAndUnlockAchievements(userId: String, stats: UserStats): List<Achievement> {
        val allAchievements = achievementDao.getAllAchievements()
        val newlyUnlocked = mutableListOf<Achievement>()

        for (achievement in allAchievements) {
            if (achievementDao.isAchievementUnlocked(userId, achievement.id)) {
                continue
            }

            val currentProgress = calculateCurrentProgress(achievement, stats)
            if (currentProgress >= achievement.requirementValue) {
                val unlocked = achievementDao.unlockAchievement(userId, achievement.id)
                if (unlocked) {
                    newlyUnlocked.add(achievement)
                }
            }
        }

        return newlyUnlocked
    }

    override suspend fun getUnlockedCount(userId: String): Int {
        return achievementDao.getUnlockedCount(userId)
    }

    override suspend fun getTotalCount(): Int {
        return achievementDao.getAllAchievements().size
    }

    private fun calculateCurrentProgress(achievement: Achievement, stats: UserStats): Double {
        return when (achievement.requirementType) {
            AchievementRequirementType.TOTAL_DISTANCE.name -> stats.totalDistanceKm
            AchievementRequirementType.TOTAL_RUNS.name -> stats.totalRuns.toDouble()
            AchievementRequirementType.STREAK_DAYS.name -> maxOf(stats.currentStreak, stats.longestStreak).toDouble()
            AchievementRequirementType.FRIENDS_COUNT.name -> stats.friendsCount.toDouble()
            AchievementRequirementType.CHALLENGES_WON.name -> stats.challengesWon.toDouble()
            AchievementRequirementType.CHALLENGES_COMPLETED.name -> stats.challengesCompleted.toDouble()
            AchievementRequirementType.MONSTER_LEVEL.name -> stats.monsterLevel.toDouble()
            AchievementRequirementType.MONSTER_HAPPINESS.name -> stats.monsterHappiness.toDouble()
            AchievementRequirementType.WEEKLY_GOAL_COMPLETED.name -> stats.weeklyGoalsCompleted.toDouble()
            AchievementRequirementType.SINGLE_RUN_DISTANCE.name -> stats.longestSingleRunKm
            else -> 0.0
        }
    }
}




