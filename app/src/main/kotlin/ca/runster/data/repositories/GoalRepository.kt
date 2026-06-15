package ca.runster.data.repositories

import ca.runster.data.dao.IGoalDao
import ca.runster.domain.WeeklyGoal
import ca.runster.domain.GoalModel
import kotlinx.datetime.LocalDate

class GoalRepository(
    private val goalDao: IGoalDao,
    private val activityRepository: IActivityRepository,
    private val goalModel: GoalModel
) : IGoalRepository {
    
    override suspend fun recomputeGoal(userId: String, weekStart: LocalDate, defaultTargetKm: Double): WeeklyGoal {
        // Get existing goal
        val existing = goalDao.get(userId, weekStart).getOrNull()
        
        // Get completed km from activity repository
        val completed = activityRepository.getTotalKmForWeek(userId, weekStart)
        
        // Use domain model to recompute goal (contains all business logic)
        val updated = goalModel.recomputeGoal(existing, userId, weekStart, completed, defaultTargetKm)
        
        // Persist the updated goal
        goalDao.upsert(updated).getOrThrow()
        
        return updated
    }
    
    override suspend fun setGoalTarget(userId: String, weekStart: LocalDate, targetKm: Double) {
        // Get current goal
        val current = goalDao.get(userId, weekStart).getOrNull()
        
        // Use domain model to create or update goal (contains all business logic)
        val updated = goalModel.createOrUpdateGoal(current, userId, weekStart, targetKm)
        
        // Persist the updated goal
        goalDao.upsert(updated).getOrThrow()
    }
    
    override suspend fun getGoal(userId: String, weekStart: LocalDate): WeeklyGoal? {
        return goalDao.get(userId, weekStart).getOrNull()
    }

    override suspend fun getAchievedGoalsCount(userId: String): Int {
        return goalDao.getAchievedCount(userId).getOrElse { 0 }
    }
}
