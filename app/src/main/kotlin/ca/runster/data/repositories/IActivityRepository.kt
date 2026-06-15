package ca.runster.data.repositories

import ca.runster.domain.RunActivity
import kotlinx.datetime.LocalDate

interface IActivityRepository {
    suspend fun addActivity(activity: RunActivity)
    suspend fun getActivitiesForWeek(userId: String, weekStart: LocalDate): List<RunActivity>
    suspend fun getTotalKmForWeek(userId: String, weekStart: LocalDate): Double
    suspend fun getActivityById(id: String): RunActivity?
    suspend fun getAllActivitiesByUser(userId: String): List<RunActivity>
} 
