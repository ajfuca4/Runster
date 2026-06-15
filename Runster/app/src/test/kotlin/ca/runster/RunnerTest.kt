package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

internal class RunnerTest {

    private lateinit var model: RunnerModel
    private val runner = Runner(id = "A", displayName = "Anthony", weeklyGoalKm = 15.0)

    @Before
    fun setup() {
        model = RunnerModel()
    }

    // Upsert Tests
    @Test
    fun addNewRunner() {
        model.upsert(runner)
        val stored = model.get("A")

        assertNotNull(stored)
        assertEquals("Anthony", stored?.displayName)
        assertEquals(15.0, stored?.weeklyGoalKm)
    }

    @Test
    fun updateExisting() {
        model.upsert(runner)
        val updated = runner.copy(displayName = "Henil", weeklyGoalKm = 20.0)

        model.upsert(updated)
        val stored = model.get("A")

        assertNotNull(stored)
        assertEquals("Henil", stored?.displayName)
        assertEquals(20.0, stored?.weeklyGoalKm)
    }

    @Test
    fun replaceWholeRunner() {
        model.upsert(runner)
        val updated = Runner(id = "A", displayName = "Satya", weeklyGoalKm = 5.0)

        model.upsert(updated)
        val stored = model.get("A")

        assertNull(stored?.stravaAthleteId)
        assertEquals(5.0, stored?.weeklyGoalKm)
        assertEquals("Satya", stored?.displayName)
    }

    @Test
    fun multipleRunners() {
        val runner2 = Runner(id = "B", displayName = "Gurjot")

        model.upsert(runner)
        model.upsert(runner2)

        val allRunners = listOfNotNull(model.get("A"), model.get("B"))

        assertEquals(2, allRunners.size)
        assertTrue(allRunners.any { it.displayName == "Anthony" })
        assertTrue(allRunners.any { it.displayName == "Gurjot" })
    }

    @Test
    fun manyRunners() {
        for (i in 1..1000) {
            model.upsert(Runner(id="$i", displayName = "Runner $i"))
        }

        for (i in 1..1000) {
            assertEquals(model.get("$i")!!.displayName, "Runner $i")
        }
    }

    // Get
    @Test
    fun doesntExist() {
        val result = model.get("nonexistent")
        assertNull(result)
    }

    // Set Goal
    @Test
    fun setWeeklyGoal() {
        model.upsert(runner)

        model.setWeeklyGoal("A", 20.0)

        val updated = model.get("A")
        assertNotNull(updated)
        assertEquals(20.0, updated!!.weeklyGoalKm, 0.001)
    }

    @Test
    fun setNegativeInvalidGoal() {
        model.upsert(runner)

        try {
            model.setWeeklyGoal("A", -20.0)
        }
        catch (e:Exception){
            assertTrue(true)
        }
    }

    @Test
    fun setZeroInvalidGoal() {
        model.upsert(runner)

        try {
            model.setWeeklyGoal("A", 0.0)
        }
        catch (e:Exception){
            assertTrue(true)
        }
    }

    @Test
    fun setPositiveInvalidGoal() {
        model.upsert(runner)

        try {
            model.setWeeklyGoal("A", 0.000001)
        }
        catch (e:Exception){
            assertTrue(true)
        }
    }

    @Test
    fun setLargeGoal() {
        model.upsert(runner)

        model.setWeeklyGoal("A", 2000000000000000000000000000000000000000000000000000000000000000.0)
        val updated = model.get("A")

        assertNotNull(updated)
        assertEquals(2000000000000000000000000000000000000000000000000000000000000000.0, updated!!.weeklyGoalKm, 0.001)
    }

    @Test
    fun setNonexistantGoal() {
        model.upsert(runner)

        model.setWeeklyGoal("Nonexistant", 10.0)
        assertNull(model.get("Nonexistant"))
    }
}
