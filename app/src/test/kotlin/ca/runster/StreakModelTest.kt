package ca.runster

import ca.runster.domain.*
import org.junit.Test
import org.junit.Assert.*
import kotlinx.datetime.*

internal class StreakModelTest {

    // Helper function to create test run activities
    private fun createRunActivity(
        id: String,
        userId: String,
        date: LocalDate,
        distanceKm: Double = 5.0
    ): RunActivity {
        return RunActivity(
            id = id,
            userId = userId,
            source = ActivitySource.STRAVA,
            startTimeUtc = date.atStartOfDayIn(TimeZone.UTC),
            distanceKm = distanceKm,
            movingTimeMin = 30
        )
    }

    @Test
    fun testCreateDefaultStreak_newUser_returnsEmptyStreak() {
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val userId = "user1"

        val streak = streakModel.createDefaultStreak(userId)

        assertEquals(userId, streak.userId)
        assertEquals(0, streak.currentDays)
        assertEquals(0, streak.longestDays)
        assertNull(streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_userRanToday_incrementsStreak() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = listOf(createRunActivity("run1", userId, today, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak = streakModel.computeStreak(null, runs, userId)

        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
        assertEquals(today, streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_userRanYesterday_incrementsStreak() {
        val userId = "user1"
        val yesterday = Clock.System.now().toLocalDateTime(TimeZone.UTC).date - DatePeriod(days = 1)
        val weekStart = yesterday - DatePeriod(days = yesterday.dayOfWeek.value - 1)

        val activities = listOf(createRunActivity("run1", userId, yesterday, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak = streakModel.computeStreak(null, runs, userId)

        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
        assertEquals(yesterday, streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_noRecentRuns_resetsStreak() {
        val userId = "user1"
        val threeDaysAgo = Clock.System.now().toLocalDateTime(TimeZone.UTC).date - DatePeriod(days = 3)
        val weekStart = threeDaysAgo - DatePeriod(days = threeDaysAgo.dayOfWeek.value - 1)

        val activities = listOf(createRunActivity("run1", userId, threeDaysAgo, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak = streakModel.computeStreak(null, runs, userId)

        assertEquals(0, streak.currentDays)
        assertEquals(0, streak.longestDays)
        assertEquals(threeDaysAgo, streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_multipleComputations_tracksCurrentAndLongest() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = listOf(createRunActivity("run1", userId, today, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak1 = streakModel.computeStreak(null, runs, userId)
        assertEquals(1, streak1.currentDays)
        assertEquals(1, streak1.longestDays)

        val streak2 = streakModel.computeStreak(streak1, runs, userId)
        assertEquals(2, streak2.currentDays)
        assertEquals(2, streak2.longestDays)
    }

    @Test
    fun testComputeStreak_longestStreakMaintained_afterCurrentResets() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = listOf(createRunActivity("run1", userId, today, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        // Build up a streak
        val streak1 = streakModel.computeStreak(null, runs, userId)
        val streakWith2 = streakModel.computeStreak(streak1, runs, userId)
        assertEquals(2, streakWith2.currentDays)
        assertEquals(2, streakWith2.longestDays)

        val oldActivities = listOf(createRunActivity("run2", userId, today - DatePeriod(days = 5), 5.0))
        val oldWeekStart = today - DatePeriod(days = 7)
        val oldRuns = activityModel.forUserInWeek(oldActivities, userId, oldWeekStart)
        val resetStreak = streakModel.computeStreak(streakWith2, oldRuns, userId)

        assertEquals(0, resetStreak.currentDays)
        assertEquals(2, resetStreak.longestDays)
    }

    @Test
    fun testComputeStreak_emptyWeek_maintainsExistingStreak() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = emptyList<RunActivity>()
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak = streakModel.computeStreak(null, runs, userId)

        assertEquals(0, streak.currentDays)
        assertEquals(0, streak.longestDays)
        assertNull(streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_multipleRunsSameDay_countsAsOneDay() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = listOf(
            createRunActivity("run1", userId, today, 5.0),
            createRunActivity("run2", userId, today, 3.0),
            createRunActivity("run3", userId, today, 2.0)
        )
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak = streakModel.computeStreak(null, runs, userId)

        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
        assertEquals(today, streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_differentUsers_independentStreaks() {
        val user1 = "user1"
        val user2 = "user2"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = listOf(createRunActivity("run1", user1, today, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs1 = activityModel.forUserInWeek(activities, user1, weekStart)
        val runs2 = activityModel.forUserInWeek(emptyList(), user2, weekStart)

        val streak1 = streakModel.computeStreak(null, runs1, user1)
        val streak2 = streakModel.computeStreak(null, runs2, user2)

        assertEquals(1, streak1.currentDays)
        assertEquals(0, streak2.currentDays)
    }

    @Test
    fun testComputeStreak_lastRunDateTracked_withMultipleRuns() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val yesterday = today - DatePeriod(days = 1)
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val activities = listOf(
            createRunActivity("run1", userId, yesterday, 5.0),
            createRunActivity("run2", userId, today, 5.0)
        )
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val streak = streakModel.computeStreak(null, runs, userId)

        assertEquals(today, streak.lastRunDate)
    }

    @Test
    fun testComputeStreak_withExistingStreak_preservesLongest() {
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val existingStreak = Streak(userId, currentDays = 5, longestDays = 10, lastRunDate = today)
        val activities = listOf(createRunActivity("run1", userId, today, 5.0))
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val runs = activityModel.forUserInWeek(activities, userId, weekStart)

        val updatedStreak = streakModel.computeStreak(existingStreak, runs, userId)

        assertEquals(6, updatedStreak.currentDays)
        assertEquals(10, updatedStreak.longestDays) // Preserves longest
    }
}
