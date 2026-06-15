package ca.runster

import ca.runster.domain.*
import org.junit.Test
import org.junit.Assert.*
import kotlinx.datetime.*


internal class ActivityModelTest {

    // Helper function to create test run activities
    private fun createRunActivity(
        id: String,
        userId: String,
        date: LocalDate,
        distanceKm: Double = 5.0,
        movingTimeMin: Int = 30
    ): RunActivity {
        return RunActivity(
            id = id,
            userId = userId,
            source = ActivitySource.STRAVA,
            startTimeUtc = date.atStartOfDayIn(TimeZone.UTC),
            distanceKm = distanceKm,
            movingTimeMin = movingTimeMin
        )
    }

    @Test
    fun testForUserInWeek_singleActivity_returnsActivity() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)
        val activity = createRunActivity("run1", userId, today, 5.0)
        val allActivities = listOf(activity)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(1, activities.size)
        assertEquals("run1", activities[0].id)
        assertEquals(5.0, activities[0].distanceKm, 0.001)
    }

    @Test
    fun testForUserInWeek_multipleActivities_allReturned() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0)
        val run2 = createRunActivity("run2", userId, today - DatePeriod(days = 1), 3.0)
        val run3 = createRunActivity("run3", userId, today - DatePeriod(days = 2), 7.0)
        val allActivities = listOf(run1, run2, run3)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(3, activities.size)
    }

    @Test
    fun testForUserInWeek_duplicateId_bothReturned() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0, 30)
        val run1Updated = createRunActivity("run1", userId, today, 10.0, 60)
        val allActivities = listOf(run1, run1Updated)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        // Both activities are returned since we're just filtering, not storing
        assertEquals(2, activities.size)
    }

    @Test
    fun testForUserInWeek_differentUsers_filtersByUserId() {
        // Arrange
        val activityModel = ActivityModel()
        val user1 = "user1"
        val user2 = "user2"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run1 = createRunActivity("run1", user1, today, 5.0)
        val run2 = createRunActivity("run2", user2, today, 3.0)
        val allActivities = listOf(run1, run2)

        // Act
        val user1Activities = activityModel.forUserInWeek(allActivities, user1, weekStart)
        val user2Activities = activityModel.forUserInWeek(allActivities, user2, weekStart)

        // Assert
        assertEquals(1, user1Activities.size)
        assertEquals("run1", user1Activities[0].id)
        assertEquals(1, user2Activities.size)
        assertEquals("run2", user2Activities[0].id)
    }

    @Test
    fun testForUserInWeek_noActivities_returnsEmptyList() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)
        val allActivities = emptyList<RunActivity>()

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertTrue(activities.isEmpty())
    }

    @Test
    fun testForUserInWeek_activitiesInWeek_returnsAll() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        // Create activities for each day of the week
        val allActivities = (0..6).map { i ->
            createRunActivity("run$i", userId, weekStart + DatePeriod(days = i), 5.0)
        }

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(7, activities.size)
    }

    @Test
    fun testForUserInWeek_activitiesOutsideWeek_filtered() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        // Create activities inside and outside the week
        val runInWeek = createRunActivity("run1", userId, weekStart, 5.0)
        val runBeforeWeek = createRunActivity("run2", userId, weekStart - DatePeriod(days = 1), 3.0)
        val runAfterWeek = createRunActivity("run3", userId, weekStart + DatePeriod(days = 7), 7.0)
        val allActivities = listOf(runInWeek, runBeforeWeek, runAfterWeek)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(1, activities.size)
        assertEquals("run1", activities[0].id)
    }

    @Test
    fun testForUserInWeek_weekBoundaries_includesStartAndEnd() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val weekStart = LocalDate(2024, 1, 1) // Monday
        val weekEnd = weekStart + DatePeriod(days = 6) // Sunday

        val runOnStart = createRunActivity("run1", userId, weekStart, 5.0)
        val runOnEnd = createRunActivity("run2", userId, weekEnd, 3.0)
        val allActivities = listOf(runOnStart, runOnEnd)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(2, activities.size)
        assertTrue(activities.any { it.id == "run1" })
        assertTrue(activities.any { it.id == "run2" })
    }

    @Test
    fun testTotalKmInWeek_noActivities_returnsZero() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)
        val allActivities = emptyList<RunActivity>()

        // Act
        val totalKm = activityModel.totalKmInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(0.0, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_singleActivity_returnsDistance() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run = createRunActivity("run1", userId, today, 5.0)
        val allActivities = listOf(run)

        // Act
        val totalKm = activityModel.totalKmInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(5.0, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_multipleActivities_sumsDistances() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0)
        val run2 = createRunActivity("run2", userId, today - DatePeriod(days = 1), 3.5)
        val run3 = createRunActivity("run3", userId, today - DatePeriod(days = 2), 7.2)
        val allActivities = listOf(run1, run2, run3)

        // Act
        val totalKm = activityModel.totalKmInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(15.7, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_activitiesOutsideWeek_notCounted() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val runInWeek = createRunActivity("run1", userId, weekStart, 5.0)
        val runOutsideWeek = createRunActivity("run2", userId, weekStart - DatePeriod(days = 7), 10.0)
        val allActivities = listOf(runInWeek, runOutsideWeek)

        // Act
        val totalKm = activityModel.totalKmInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(5.0, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_differentUsers_separateTotals() {
        // Arrange
        val activityModel = ActivityModel()
        val user1 = "user1"
        val user2 = "user2"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run1 = createRunActivity("run1", user1, today, 5.0)
        val run2 = createRunActivity("run2", user1, today - DatePeriod(days = 1), 3.0)
        val run3 = createRunActivity("run3", user2, today, 10.0)
        val allActivities = listOf(run1, run2, run3)

        // Act
        val user1Total = activityModel.totalKmInWeek(allActivities, user1, weekStart)
        val user2Total = activityModel.totalKmInWeek(allActivities, user2, weekStart)

        // Assert
        assertEquals(8.0, user1Total, 0.001)
        assertEquals(10.0, user2Total, 0.001)
    }

    @Test
    fun testForUserInWeek_activityWithDecimalDistance_preservesAccuracy() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run = createRunActivity("run1", userId, today, 5.678)
        val allActivities = listOf(run)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(1, activities.size)
        assertEquals(5.678, activities[0].distanceKm, 0.001)
    }

    @Test
    fun testForUserInWeek_multipleSameDay_allReturned() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val weekStart = today - DatePeriod(days = today.dayOfWeek.value - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0)
        val run2 = createRunActivity("run2", userId, today, 3.0)
        val run3 = createRunActivity("run3", userId, today, 2.0)
        val allActivities = listOf(run1, run2, run3)

        // Act
        val activities = activityModel.forUserInWeek(allActivities, userId, weekStart)

        // Assert
        assertEquals(3, activities.size)
    }
}
