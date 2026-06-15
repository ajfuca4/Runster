package ca.runster

import ca.runster.domain.*
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate
import java.time.ZoneOffset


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
            startTimeUtc = date.atStartOfDay().toInstant(ZoneOffset.UTC),
            distanceKm = distanceKm,
            movingTimeMin = movingTimeMin
        )
    }

    @Test
    fun testAdd_singleActivity_storesSuccessfully() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)
        val activity = createRunActivity("run1", userId, today, 5.0)

        // Act
        activityModel.add(activity)
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(1, activities.size)
        assertEquals("run1", activities[0].id)
        assertEquals(5.0, activities[0].distanceKm, 0.001)
    }

    @Test
    fun testAdd_multipleActivities_allStored() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0)
        val run2 = createRunActivity("run2", userId, today.minusDays(1), 3.0)
        val run3 = createRunActivity("run3", userId, today.minusDays(2), 7.0)

        // Act
        activityModel.add(run1)
        activityModel.add(run2)
        activityModel.add(run3)
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(3, activities.size)
    }

    @Test
    fun testAdd_duplicateId_replacesOldActivity() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0, 30)
        val run1Updated = createRunActivity("run1", userId, today, 10.0, 60)

        // Act
        activityModel.add(run1)
        activityModel.add(run1Updated)
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(1, activities.size)
        assertEquals("run1", activities[0].id)
        assertEquals(10.0, activities[0].distanceKm, 0.001)
        assertEquals(60, activities[0].movingTimeMin)
    }

    @Test
    fun testAdd_differentUsers_separateStorage() {
        // Arrange
        val activityModel = ActivityModel()
        val user1 = "user1"
        val user2 = "user2"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run1 = createRunActivity("run1", user1, today, 5.0)
        val run2 = createRunActivity("run2", user2, today, 3.0)

        // Act
        activityModel.add(run1)
        activityModel.add(run2)
        val user1Activities = activityModel.forUserInWeek(user1, weekStart)
        val user2Activities = activityModel.forUserInWeek(user2, weekStart)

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
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Act
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertTrue(activities.isEmpty())
    }

    @Test
    fun testForUserInWeek_activitiesInWeek_returnsAll() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Add activities for each day of the week
        for (i in 0..6) {
            val run = createRunActivity("run$i", userId, weekStart.plusDays(i.toLong()), 5.0)
            activityModel.add(run)
        }

        // Act
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(7, activities.size)
    }

    @Test
    fun testForUserInWeek_activitiesOutsideWeek_filtered() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Add activities inside and outside the week
        val runInWeek = createRunActivity("run1", userId, weekStart, 5.0)
        val runBeforeWeek = createRunActivity("run2", userId, weekStart.minusDays(1), 3.0)
        val runAfterWeek = createRunActivity("run3", userId, weekStart.plusDays(7), 7.0)

        activityModel.add(runInWeek)
        activityModel.add(runBeforeWeek)
        activityModel.add(runAfterWeek)

        // Act
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(1, activities.size)
        assertEquals("run1", activities[0].id)
    }

    @Test
    fun testForUserInWeek_weekBoundaries_includesStartAndEnd() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val weekStart = LocalDate.of(2024, 1, 1) // Monday
        val weekEnd = weekStart.plusDays(6) // Sunday

        val runOnStart = createRunActivity("run1", userId, weekStart, 5.0)
        val runOnEnd = createRunActivity("run2", userId, weekEnd, 3.0)

        activityModel.add(runOnStart)
        activityModel.add(runOnEnd)

        // Act
        val activities = activityModel.forUserInWeek(userId, weekStart)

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
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        // Act
        val totalKm = activityModel.totalKmInWeek(userId, weekStart)

        // Assert
        assertEquals(0.0, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_singleActivity_returnsDistance() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run = createRunActivity("run1", userId, today, 5.0)
        activityModel.add(run)

        // Act
        val totalKm = activityModel.totalKmInWeek(userId, weekStart)

        // Assert
        assertEquals(5.0, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_multipleActivities_sumsDistances() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0)
        val run2 = createRunActivity("run2", userId, today.minusDays(1), 3.5)
        val run3 = createRunActivity("run3", userId, today.minusDays(2), 7.2)

        activityModel.add(run1)
        activityModel.add(run2)
        activityModel.add(run3)

        // Act
        val totalKm = activityModel.totalKmInWeek(userId, weekStart)

        // Assert
        assertEquals(15.7, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_activitiesOutsideWeek_notCounted() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val runInWeek = createRunActivity("run1", userId, weekStart, 5.0)
        val runOutsideWeek = createRunActivity("run2", userId, weekStart.minusDays(7), 10.0)

        activityModel.add(runInWeek)
        activityModel.add(runOutsideWeek)

        // Act
        val totalKm = activityModel.totalKmInWeek(userId, weekStart)

        // Assert
        assertEquals(5.0, totalKm, 0.001)
    }

    @Test
    fun testTotalKmInWeek_differentUsers_separateTotals() {
        // Arrange
        val activityModel = ActivityModel()
        val user1 = "user1"
        val user2 = "user2"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run1 = createRunActivity("run1", user1, today, 5.0)
        val run2 = createRunActivity("run2", user1, today.minusDays(1), 3.0)
        val run3 = createRunActivity("run3", user2, today, 10.0)

        activityModel.add(run1)
        activityModel.add(run2)
        activityModel.add(run3)

        // Act
        val user1Total = activityModel.totalKmInWeek(user1, weekStart)
        val user2Total = activityModel.totalKmInWeek(user2, weekStart)

        // Assert
        assertEquals(8.0, user1Total, 0.001)
        assertEquals(10.0, user2Total, 0.001)
    }

    @Test
    fun testAdd_activityWithDecimalDistance_storesAccurately() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run = createRunActivity("run1", userId, today, 5.678)
        activityModel.add(run)

        // Act
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(5.678, activities[0].distanceKm, 0.001)
    }

    @Test
    fun testForUserInWeek_multipleSameDay_allReturned() {
        // Arrange
        val activityModel = ActivityModel()
        val userId = "user1"
        val today = LocalDate.now()
        val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val run1 = createRunActivity("run1", userId, today, 5.0)
        val run2 = createRunActivity("run2", userId, today, 3.0)
        val run3 = createRunActivity("run3", userId, today, 2.0)

        activityModel.add(run1)
        activityModel.add(run2)
        activityModel.add(run3)

        // Act
        val activities = activityModel.forUserInWeek(userId, weekStart)

        // Assert
        assertEquals(3, activities.size)
    }
}
