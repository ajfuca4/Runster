package ca.runster

import ca.runster.domain.AvatarMood
import ca.runster.domain.GameState
import org.junit.Assert.*
import org.junit.Test

class GameStateTest {

    private fun createGameState(
        weeklyProgressKm: Double = 5.0,
        weeklyGoalKm: Double = 10.0,
        xp: Int = 50,
        xpToNextLevel: Int = 100
    ) = GameState(
        level = 1,
        xp = xp,
        xpToNextLevel = xpToNextLevel,
        happiness = 50f,
        maxHappiness = 100,
        energy = 50,
        mood = AvatarMood.NEUTRAL,
        weeklyProgressKm = weeklyProgressKm,
        weeklyGoalKm = weeklyGoalKm,
        runsThisWeek = 2,
        kmToday = 3f,
        activeChallengesCount = 1,
        achievementsUnlocked = 5,
        totalAchievements = 20,
        displayName = "TestRunner"
    )

    @Test
    fun weeklyProgressPercentage_halfwayToGoal() {
        val state = createGameState(weeklyProgressKm = 5.0, weeklyGoalKm = 10.0)
        assertEquals(0.5, state.weeklyProgressPercentage, 0.001)
    }

    @Test
    fun weeklyProgressPercentage_goalAchieved() {
        val state = createGameState(weeklyProgressKm = 10.0, weeklyGoalKm = 10.0)
        assertEquals(1.0, state.weeklyProgressPercentage, 0.001)
    }

    @Test
    fun weeklyProgressPercentage_exceededGoal_cappedAtOne() {
        val state = createGameState(weeklyProgressKm = 15.0, weeklyGoalKm = 10.0)
        assertEquals(1.0, state.weeklyProgressPercentage, 0.001)
    }

    @Test
    fun weeklyProgressPercentage_zeroGoal_returnsZero() {
        val state = createGameState(weeklyProgressKm = 5.0, weeklyGoalKm = 0.0)
        assertEquals(0.0, state.weeklyProgressPercentage, 0.001)
    }

    @Test
    fun weeklyProgressPercentage_noProgress() {
        val state = createGameState(weeklyProgressKm = 0.0, weeklyGoalKm = 10.0)
        assertEquals(0.0, state.weeklyProgressPercentage, 0.001)
    }

    @Test
    fun isWeeklyGoalOnTrack_at70Percent_returnsTrue() {
        val state = createGameState(weeklyProgressKm = 7.0, weeklyGoalKm = 10.0)
        assertTrue(state.isWeeklyGoalOnTrack)
    }

    @Test
    fun isWeeklyGoalOnTrack_below70Percent_returnsFalse() {
        val state = createGameState(weeklyProgressKm = 6.9, weeklyGoalKm = 10.0)
        assertFalse(state.isWeeklyGoalOnTrack)
    }

    @Test
    fun isWeeklyGoalOnTrack_goalAchieved_returnsTrue() {
        val state = createGameState(weeklyProgressKm = 10.0, weeklyGoalKm = 10.0)
        assertTrue(state.isWeeklyGoalOnTrack)
    }

    @Test
    fun isWeeklyGoalAchieved_exactlyAtGoal_returnsTrue() {
        val state = createGameState(weeklyProgressKm = 10.0, weeklyGoalKm = 10.0)
        assertTrue(state.isWeeklyGoalAchieved)
    }

    @Test
    fun isWeeklyGoalAchieved_exceededGoal_returnsTrue() {
        val state = createGameState(weeklyProgressKm = 12.0, weeklyGoalKm = 10.0)
        assertTrue(state.isWeeklyGoalAchieved)
    }

    @Test
    fun isWeeklyGoalAchieved_belowGoal_returnsFalse() {
        val state = createGameState(weeklyProgressKm = 9.9, weeklyGoalKm = 10.0)
        assertFalse(state.isWeeklyGoalAchieved)
    }

    @Test
    fun xpProgress_halfwayToNextLevel() {
        val state = createGameState(xp = 50, xpToNextLevel = 100)
        assertEquals(0.5f, state.xpProgress, 0.001f)
    }

    @Test
    fun xpProgress_almostNextLevel() {
        val state = createGameState(xp = 99, xpToNextLevel = 100)
        assertEquals(0.99f, state.xpProgress, 0.001f)
    }

    @Test
    fun xpProgress_noXp() {
        val state = createGameState(xp = 0, xpToNextLevel = 100)
        assertEquals(0f, state.xpProgress, 0.001f)
    }

    @Test
    fun xpProgress_zeroXpToNextLevel_returnsZero() {
        val state = createGameState(xp = 50, xpToNextLevel = 0)
        assertEquals(0f, state.xpProgress, 0.001f)
    }

    @Test
    fun xpProgress_cappedAtOne() {
        val state = createGameState(xp = 150, xpToNextLevel = 100)
        assertEquals(1f, state.xpProgress, 0.001f)
    }
}



