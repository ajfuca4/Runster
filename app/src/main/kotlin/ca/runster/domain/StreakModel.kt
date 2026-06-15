package ca.runster.domain

import kotlinx.datetime.*

class StreakModel(
    private val activityModel: ActivityModel
) {

    fun createDefaultStreak(userId: String): Streak {
        return Streak(userId, 0, 0, null)
    }
    
    fun computeStreak(
        existing: Streak?,
        runs: List<RunActivity>,
        userId: String
    ): Streak {
        val currentStreak = existing ?: createDefaultStreak(userId)
        val runDates = runs.map { it.startTimeUtc.toLocalDateTime(TimeZone.UTC).date }.toSet()
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val ranToday = runDates.contains(today)
        val ranYesterday = runDates.contains(today.minus(DatePeriod(days = 1)))
        
        val newCurrent = when {
            ranToday -> currentStreak.currentDays + 1
            ranYesterday -> currentStreak.currentDays + 1
            else -> 0
        }
        val newLongest = maxOf(currentStreak.longestDays, newCurrent)
        val newLast: LocalDate? = runDates.maxOrNull() ?: currentStreak.lastRunDate

        return currentStreak.copy(
            currentDays = newCurrent,
            longestDays = newLongest,
            lastRunDate = newLast
        )
    }
}
