package ca.runster.domain

import kotlinx.datetime.*

open class ActivityModel {
    // filters and calculates stats from run activities
    fun forUserInWeek(activities: List<RunActivity>, userId: String, weekStart: LocalDate): List<RunActivity> {
        val weekEnd = weekStart.plus(DatePeriod(days = 6))
        val userActivities = activities.filter { it.userId == userId }
        return userActivities.filter { a ->
            val d = a.startTimeUtc.toLocalDateTime(TimeZone.UTC).date
            d >= weekStart && d <= weekEnd
        }
    }


    //sums up km for a user in a given week
    fun totalKmInWeek(activities: List<RunActivity>, userId: String, weekStart: LocalDate): Double {
        val weekActivities = forUserInWeek(activities, userId, weekStart)
        return weekActivities.sumOf { it.distanceKm }
    }


    // sorts activities newest first
    fun sortedByDescendingStartTime(activities: List<RunActivity>): List<RunActivity> {
        return activities.sortedByDescending { it.startTimeUtc }
    }
}
