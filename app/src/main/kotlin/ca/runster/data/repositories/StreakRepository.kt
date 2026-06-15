package ca.runster.data.repositories

import ca.runster.data.dao.IStreakDao
import ca.runster.domain.Streak
import ca.runster.domain.StreakModel
import kotlinx.datetime.*

class StreakRepository(
    private val streakDao: IStreakDao,
    private val activityRepository: IActivityRepository,
    private val streakModel: StreakModel
) : IStreakRepository {
    
    override suspend fun updateStreak(userId: String, weekStart: LocalDate): Streak {
        // Get existing streak
        val existing = streakDao.get(userId).getOrNull()
        
        // Get runs for the week from activity repository
        val runs = activityRepository.getActivitiesForWeek(userId, weekStart)
        
        // Use domain model to compute streak (contains all business logic)
        val updated = streakModel.computeStreak(existing, runs, userId)
        
        // Persist the updated streak
        streakDao.upsert(updated).getOrThrow()
        
        return updated
    }
    
    override suspend fun getStreak(userId: String): Streak {
        // Get existing streak or use domain model to create default
        return streakDao.get(userId).getOrNull() ?: streakModel.createDefaultStreak(userId)
    }
}

