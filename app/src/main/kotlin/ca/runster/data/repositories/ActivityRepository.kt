package ca.runster.data.repositories

import ca.runster.data.dao.IActivityDao
import ca.runster.domain.ActivityModel
import ca.runster.domain.RunActivity
import kotlinx.datetime.LocalDate

//wraps activity dao and provides higher level operations
class ActivityRepository(
    private val activityDao: IActivityDao,
    private val activityModel: ActivityModel = ActivityModel()
) : IActivityRepository {
    
    override suspend fun addActivity(activity: RunActivity) {
        activityDao.add(activity).getOrThrow()
    }
    
    override suspend fun getActivitiesForWeek(userId: String, weekStart: LocalDate): List<RunActivity> {
        val allActivities = activityDao.getAllByUser(userId).getOrElse { emptyList() }
        return activityModel.forUserInWeek(allActivities, userId, weekStart)
    }
    
    override suspend fun getTotalKmForWeek(userId: String, weekStart: LocalDate): Double {
        val allActivities = activityDao.getAllByUser(userId).getOrElse { emptyList() }
        return activityModel.totalKmInWeek(allActivities, userId, weekStart)
    }
    
    override suspend fun getActivityById(id: String): RunActivity? {
        return activityDao.getById(id).getOrNull()
    }
    
    override suspend fun getAllActivitiesByUser(userId: String): List<RunActivity> {
        val activities = activityDao.getAllByUser(userId).getOrElse { emptyList() } 
        return activityModel.sortedByDescendingStartTime(activities)
    }
}
