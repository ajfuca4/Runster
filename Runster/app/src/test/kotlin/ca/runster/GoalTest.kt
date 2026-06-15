package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate


internal class GoalTest {

    private lateinit var activityModel: ActivityModel
    private lateinit var goalModel: GoalModel
    private val userId1 = "ABC123"
    private val userId2 = "DEF456"
    private val weekStart1 = LocalDate.of(2025, 10, 6)
    private val weekStart2 = LocalDate.of(2025, 10, 13)


    @Before
    fun testSetup() {
        activityModel = ActivityModel()
        goalModel = GoalModel(activityModel)
    }

    // Get Tests
    @Test
    fun noGoalsExist() {
        assertNull(goalModel.get(userId1, weekStart1))
    }

    @Test
    fun goalExists() {
        goalModel.setTarget(userId1, weekStart1, 12.0)
        val result = goalModel.get(userId1, weekStart1)

        assertEquals(12.0, result!!.targetKm, 0.001)
    }

    @Test
    fun selectsCorrectGoalsMultiuser() {
        goalModel.setTarget(userId1, weekStart1, 12.0)
        goalModel.setTarget(userId2, weekStart1, 15.0)

        val result = goalModel.get(userId1, weekStart1)

        assertEquals(12.0, result!!.targetKm, 0.001)
    }

    @Test
    fun selectsCorrectGoalsMultipleGoals() {
        goalModel.setTarget(userId1, weekStart1, 12.0)
        goalModel.setTarget(userId1, weekStart2, 15.0)

        val result = goalModel.get(userId1, weekStart2)

        assertEquals(15.0, result!!.targetKm, 0.001)
    }

    @Test
    fun getNonexistantRunnerGoals() {
        assertNull(goalModel.get("nonexistant", weekStart1))
    }

    // Set target tests
    @Test
    fun createsNewGoal() {
        goalModel.setTarget(userId1, weekStart1, 20.0)

        val stored = goalModel.get(userId1, weekStart1)
        assertNotNull(stored)
        assertEquals(20.0, stored!!.targetKm, 0.001)
        assertEquals(GoalStatus.BEHIND, stored.status)
    }

    @Test
    fun updateExisting() {
        goalModel.setTarget(userId1, weekStart1, 10.0)
        goalModel.setTarget(userId1, weekStart1, 25.0)

        val stored = goalModel.get(userId1, weekStart1)
        assertEquals(25.0, stored!!.targetKm, 0.001)
    }

    @Test
    fun invalidNegativeGoal() {
        goalModel.setTarget(userId1, weekStart1, -5.0)
        val stored = goalModel.get(userId1, weekStart1)
        assertEquals(0.01, stored!!.targetKm, 0.001)
    }

    @Test
    fun invalidZeroGoal() {
        goalModel.setTarget(userId1, weekStart1, 0.0)
        val stored = goalModel.get(userId1, weekStart1)
        assertEquals(0.01, stored!!.targetKm, 0.001)
    }

    @Test
    fun invalidPositiveGoal() {
        goalModel.setTarget(userId1, weekStart1, 0.00001)
        val stored = goalModel.get(userId1, weekStart1)
        assertEquals(0.01, stored!!.targetKm, 0.001)
    }

    @Test
    fun setLargeGoal() {
        goalModel.setTarget(userId1, weekStart1, 40000000000000000000000000000000000000000000000000.0)
        val stored = goalModel.get(userId1, weekStart1)
        assertEquals(40000000000000000000000000000000000000000000000000.0, stored!!.targetKm, 0.001)
    }

    @Test
    fun setDecimalGoal() {
        goalModel.setTarget(userId1, weekStart1, 5.2)
        val stored = goalModel.get(userId1, weekStart1)
        assertEquals(5.2, stored!!.targetKm, 0.001)
    }

    // Recompute Tests

    @Test
    fun updateStatusAchieved() {
        class FakeActivityModel(private val km: Double) : ActivityModel() {
            override fun totalKmInWeek(userId: String, weekStart: LocalDate): Double = km
        }

        val fakeActivityModel = FakeActivityModel(km = 12.0)
        goalModel = GoalModel(fakeActivityModel)
        goalModel.setTarget(userId1, weekStart1, 10.0)
        val result = goalModel.recompute(userId1, weekStart1)

        assertNotNull(result)
        assertEquals(GoalStatus.ACHIEVED, result.status)
        assertEquals(12.0, result.completedKm, 0.001)
        assertEquals(10.0, result.targetKm, 0.001)
        assertEquals(result, goalModel.get(userId1, weekStart1))
    }

    @Test
    fun updateStatusOnTrack() {
        class FakeActivityModel(private val km: Double) : ActivityModel() {
            override fun totalKmInWeek(userId: String, weekStart: LocalDate): Double = km
        }

        val fakeActivityModel = FakeActivityModel(km = 7.0)
        goalModel = GoalModel(fakeActivityModel)
        goalModel.setTarget(userId1, weekStart1, 10.0)
        val result = goalModel.recompute(userId1, weekStart1)

        assertNotNull(result)
        assertEquals(GoalStatus.ON_TRACK, result.status)
        assertEquals(7.0, result.completedKm, 0.001)
        assertEquals(10.0, result.targetKm, 0.001)
        assertEquals(result, goalModel.get(userId1, weekStart1))
    }

    @Test
    fun updateStatusBehind() {
        class FakeActivityModel(private val km: Double) : ActivityModel() {
            override fun totalKmInWeek(userId: String, weekStart: LocalDate): Double = km
        }

        val fakeActivityModel = FakeActivityModel(km = 6.9)
        goalModel = GoalModel(fakeActivityModel)
        goalModel.setTarget(userId1, weekStart1, 10.0)
        val result = goalModel.recompute(userId1, weekStart1)

        assertNotNull(result)
        assertEquals(GoalStatus.BEHIND, result.status)
        assertEquals(6.9, result.completedKm, 0.001)
        assertEquals(10.0, result.targetKm, 0.001)
        assertEquals(result, goalModel.get(userId1, weekStart1))
    }
}