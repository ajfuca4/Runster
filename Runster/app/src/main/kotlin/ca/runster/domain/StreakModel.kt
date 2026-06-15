package ca.runster.domain

import java.time.LocalDate
import java.time.ZoneOffset
class StreakModel(
    private val activityModel: ActivityModel
) {
    private val streaks: MutableMap<String, Streak> = mutableMapOf()
    fun update(userId: String, weekStart: LocalDate): Streak {
        val existing = streaks[userId] ?: Streak(userId, 0, 0, null)
        val runs = activityModel.forUserInWeek(userId, weekStart)
        val runDates = runs.map { it.startTimeUtc.atZone(ZoneOffset.UTC).toLocalDate() }.toSet()
        val today = LocalDate.now()
        val ranToday = runDates.contains(today)
        val ranYesterday = runDates.contains(today.minusDays(1))
        val newCurrent = when {
            ranToday -> existing.currentDays + 1
            ranYesterday -> existing.currentDays + 1
            else -> 0
        }
        val newLongest = maxOf(existing.longestDays, newCurrent)
        val newLast = (runDates.maxOrNull() ?: existing.lastRunDate)

        val updated = existing.copy(currentDays = newCurrent, longestDays = newLongest, lastRunDate = newLast)
        streaks[userId] = updated
        return updated
    }

    fun get(userId: String): Streak = streaks[userId] ?: Streak(userId, 0, 0, null)
}
