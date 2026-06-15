package ca.runster.domain

import ca.runster.data.repositories.AchievementRepository
import ca.runster.data.repositories.IAchievementRepository
import ca.runster.data.dao.ActivityDao
import ca.runster.data.dao.AvatarDao
import ca.runster.data.dao.ChallengeDao
import ca.runster.data.dao.FriendsDao
import ca.runster.data.dao.GoalDao
import ca.runster.data.dao.IActivityDao
import ca.runster.data.dao.IAvatarDao
import ca.runster.data.dao.IChallengeDao
import ca.runster.data.dao.IFriendsDao
import ca.runster.data.dao.IGoalDao
import ca.runster.data.dao.IStreakDao
import ca.runster.data.dao.StreakDao

//handles unlocking and tracking achievements based on user stats
class AchievementService(
    private val achievementRepository: IAchievementRepository = AchievementRepository(),
    private val activityDao: IActivityDao = ActivityDao(),
    private val streakDao: IStreakDao = StreakDao(),
    private val friendsDao: IFriendsDao = FriendsDao(),
    private val challengeDao: IChallengeDao = ChallengeDao(),
    private val avatarDao: IAvatarDao = AvatarDao(),
    private val goalDao: IGoalDao = GoalDao()
) {
// gathers all user stats needed for achievement checking
    suspend fun getUserStats(userId: String): UserStats {
        val activities = activityDao.getAllByUser(userId).getOrElse { emptyList() }
        val streak = streakDao.get(userId).getOrNull()
        
        val friendshipsA = friendsDao.getFriendshipsAsUserA(userId).getOrElse { emptyList() }
        val friendshipsB = friendsDao.getFriendshipsAsUserB(userId).getOrElse { emptyList() }
        val friendsCount = (friendshipsA.map { it.user_id_b } + friendshipsB.map { it.user_id_a }).toSet().size
        
        val challenges = challengeDao.getAllByUser(userId).getOrElse { emptyList() }
        val avatar = avatarDao.get(userId).getOrNull()
        val completedGoals = goalDao.getAchievedCount(userId).getOrElse { 0 }

        val totalDistance = activities.sumOf { it.distanceKm }
        val totalRuns = activities.size
        val longestSingleRun = activities.maxOfOrNull { it.distanceKm } ?: 0.0
        val completedChallenges = challenges.count { 
            it.status == ChallengeStatus.COMPLETED 
        }
        val wonChallenges = challenges.count { 
            it.status == ChallengeStatus.COMPLETED && it.winnerId == userId 
        }

        return UserStats(
            totalDistanceKm = totalDistance,
            totalRuns = totalRuns,
            currentStreak = streak?.currentDays ?: 0,
            longestStreak = streak?.longestDays ?: 0,
            friendsCount = friendsCount,
            challengesCompleted = completedChallenges,
            challengesWon = wonChallenges,
            monsterLevel = avatar?.level ?: 1,
            monsterHappiness = avatar?.happiness ?: 100f,
            weeklyGoalsCompleted = completedGoals,
            longestSingleRunKm = longestSingleRun
        )
    }

//gets progress toward all achievements with percent completion
    suspend fun getAchievementProgress(userId: String): List<AchievementProgress> {
        val stats = getUserStats(userId)
        return achievementRepository.getAchievementProgress(userId, stats)
    }

    suspend fun checkAndUnlockAchievements(userId: String): List<Achievement> {
        val stats = getUserStats(userId)
        return achievementRepository.checkAndUnlockAchievements(userId, stats)
    }

    suspend fun getUnlockedCount(userId: String): Int {
        return achievementRepository.getUnlockedCount(userId)
    }

    suspend fun getTotalCount(): Int {
        return achievementRepository.getTotalCount()
    }
}
