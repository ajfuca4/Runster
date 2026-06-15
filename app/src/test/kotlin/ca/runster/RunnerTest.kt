package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test


internal class RunnerTest {

    private lateinit var model: RunnerModel
    private val runner = Runner(id = "A", displayName = "Anthony", weeklyGoalKm = 15.0)

    @Before
    fun setup() {
        model = RunnerModel()
    }

    // Business logic tests for setWeeklyGoalForRunner
    @Test
    fun setWeeklyGoalForRunner_updatesGoal() {
        val updated = model.setWeeklyGoalForRunner(runner, 20.0)

        assertEquals("A", updated.id)
        assertEquals("Anthony", updated.displayName)
        assertEquals(20.0, updated.weeklyGoalKm, 0.001)
    }

    @Test
    fun setWeeklyGoalForRunner_validatesNegativeGoal() {
        val updated = model.setWeeklyGoalForRunner(runner, -20.0)

        assertEquals(0.01, updated.weeklyGoalKm, 0.001)
    }

    @Test
    fun setWeeklyGoalForRunner_validatesZeroGoal() {
        val updated = model.setWeeklyGoalForRunner(runner, 0.0)

        assertEquals(0.01, updated.weeklyGoalKm, 0.001)
    }

    @Test
    fun setWeeklyGoalForRunner_validatesSmallGoal() {
        val updated = model.setWeeklyGoalForRunner(runner, 0.000001)

        assertEquals(0.01, updated.weeklyGoalKm, 0.001)
    }

    @Test
    fun setWeeklyGoalForRunner_allowsLargeGoal() {
        val updated = model.setWeeklyGoalForRunner(runner, 2000000000000000000000000000000000000000000000000000000000000000.0)

        assertEquals(2000000000000000000000000000000000000000000000000000000000000000.0, updated.weeklyGoalKm, 0.001)
    }

    @Test
    fun setWeeklyGoalForRunner_preservesOtherFields() {
        val runnerWithStrava = Runner(
            id = "A",
            displayName = "Anthony",
            weeklyGoalKm = 15.0,
            stravaAthleteId = 12345L
        )
        val updated = model.setWeeklyGoalForRunner(runnerWithStrava, 25.0)

        assertEquals("Anthony", updated.displayName)
        assertEquals(12345L, updated.stravaAthleteId)
        assertEquals(25.0, updated.weeklyGoalKm, 0.001)
    }
}
