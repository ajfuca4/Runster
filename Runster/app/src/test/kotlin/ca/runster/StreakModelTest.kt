package ca.runster

import ca.runster.domain.*
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate
import java.time.ZoneOffset

internal class StreakModelTest {

    private fun createActivityModelWithRuns(runs: List<RunActivity>): ActivityModel {
        val activityModel = ActivityModel()
        runs.forEach { activityModel.add(it) }
        return activityModel
    }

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
            startTimeUtc = date.atStartOfDay().toInstant(ZoneOffset.UTC),
            distanceKm = distanceKm,
            movingTimeMin = 30
        )
    }

    @Test
    fun testGetStreak_newUser_returnsEmptyStreak() {
        
        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)
        val userId = "user1"

        
        val streak = streakModel.get(userId)

        
        assertEquals(userId, streak.userId)
        assertEquals(0, streak.currentDays)
        assertEquals(0, streak.longestDays)
        assertNull(streak.lastRunDate)
    }

    @Test
    fun testUpdate_userRanToday_incrementsStreak() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", userId, today, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        
        val streak = streakModel.update(userId, weekStart)

        
        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
        assertEquals(today, streak.lastRunDate)
    }

    @Test
    fun testUpdate_userRanYesterday_incrementsStreak() {
        
        val userId = "user1"
        val yesterday = LocalDate.now().minusDays(1)
        val weekStart = yesterday.minusDays(yesterday.dayOfWeek.value.toLong() - 1)

        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", userId, yesterday, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        
        val streak = streakModel.update(userId, weekStart)

        
        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
        assertEquals(yesterday, streak.lastRunDate)
    }

    @Test
    fun testUpdate_noRecentRuns_resetsStreak() {
        
        val userId = "user1"
        val threeDaysAgo = LocalDate.now().minusDays(3)
        val weekStart = threeDaysAgo.minusDays(threeDaysAgo.dayOfWeek.value.toLong() - 1)

        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", userId, threeDaysAgo, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        
        val streak = streakModel.update(userId, weekStart)

        
        assertEquals(0, streak.currentDays)
        assertEquals(0, streak.longestDays)
        assertEquals(threeDaysAgo, streak.lastRunDate)
    }

    @Test
    fun testUpdate_multipleUpdates_tracksCurrentAndLongest() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", userId, today, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        val streak1 = streakModel.update(userId, weekStart)
        
        assertEquals(1, streak1.currentDays)
        assertEquals(1, streak1.longestDays)

        val streak2 = streakModel.update(userId, weekStart)
        
        assertEquals(2, streak2.currentDays)
        assertEquals(2, streak2.longestDays)
    }

    @Test
    fun testUpdate_longestStreakMaintained_afterCurrentResets() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", userId, today, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        // Build up a streak
        streakModel.update(userId, weekStart)
        val streakWith2 = streakModel.update(userId, weekStart)
        
        assertEquals(2, streakWith2.currentDays)
        assertEquals(2, streakWith2.longestDays)

        activityModel.add(createRunActivity("run2", userId, today.minusDays(5), 5.0))
        val oldWeekStart = today.minusDays(7)
        val resetStreak = streakModel.update(userId, oldWeekStart)
        
        assertEquals(0, resetStreak.currentDays)
        assertEquals(2, resetStreak.longestDays)
    }

    @Test
    fun testUpdate_emptyWeek_maintainsExistingStreak() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val activityModel = ActivityModel()
        val streakModel = StreakModel(activityModel)

        val streak = streakModel.update(userId, weekStart)

        
        assertEquals(0, streak.currentDays)
        assertEquals(0, streak.longestDays)
        assertNull(streak.lastRunDate)
    }

    @Test
    fun testUpdate_multipleRunsSameDay_countsAsOneDay() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Add multiple runs on the same day
        val activityModel = createActivityModelWithRuns(
            listOf(
                createRunActivity("run1", userId, today, 5.0),
                createRunActivity("run2", userId, today, 3.0),
                createRunActivity("run3", userId, today, 2.0)
            )
        )
        val streakModel = StreakModel(activityModel)

        
        val streak = streakModel.update(userId, weekStart)
        
        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
        assertEquals(today, streak.lastRunDate)
    }

    @Test
    fun testUpdate_differentUsers_independentStreaks() {
        
        val user1 = "user1"
        val user2 = "user2"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Add run for user1 only
        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", user1, today, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        val streak1 = streakModel.update(user1, weekStart)
        val streak2 = streakModel.update(user2, weekStart)
        
        assertEquals(1, streak1.currentDays)
        assertEquals(0, streak2.currentDays)
    }

    @Test
    fun testUpdate_lastRunDateTracked_withMultipleRuns() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Add runs on different days
        val activityModel = createActivityModelWithRuns(
            listOf(
                createRunActivity("run1", userId, yesterday, 5.0),
                createRunActivity("run2", userId, today, 5.0)
            )
        )
        val streakModel = StreakModel(activityModel)

        
        val streak = streakModel.update(userId, weekStart)
        
        assertEquals(today, streak.lastRunDate)
    }

    @Test
    fun testGet_afterUpdate_returnsUpdatedStreak() {
        
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val activityModel = createActivityModelWithRuns(
            listOf(createRunActivity("run1", userId, today, 5.0))
        )
        val streakModel = StreakModel(activityModel)

        
        streakModel.update(userId, weekStart)
        val retrievedStreak = streakModel.get(userId)

        
        assertEquals(1, retrievedStreak.currentDays)
        assertEquals(1, retrievedStreak.longestDays)
        assertEquals(today, retrievedStreak.lastRunDate)
    }
}
