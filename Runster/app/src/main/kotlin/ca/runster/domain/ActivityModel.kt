package ca.runster.domain

import java.time.LocalDate
import java.time.ZoneOffset

open class ActivityModel {
    private val activitiesByUser: MutableMap<String, MutableList<RunActivity>> = mutableMapOf()

    fun add(activity: RunActivity) {
        val list = activitiesByUser.getOrPut(activity.userId) { mutableListOf() }
        list.removeAll { it.id == activity.id }
        list.add(activity)
    }

    fun forUserInWeek(userId: String, weekStart: LocalDate): List<RunActivity> {
        val weekEnd = weekStart.plusDays(6)
        val all = activitiesByUser[userId].orEmpty()
        return all.filter { a ->
            val d = a.startTimeUtc.atZone(ZoneOffset.UTC).toLocalDate()
            !d.isBefore(weekStart) && !d.isAfter(weekEnd)
        }
    }

    open fun totalKmInWeek(userId: String, weekStart: LocalDate): Double =
        forUserInWeek(userId, weekStart).sumOf { it.distanceKm }
}
