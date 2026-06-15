package ca.runster

import ca.runster.domain.UserStats
import org.junit.Assert.*
import org.junit.Test

class UserStatsTest {

    @Test
    fun userStats_defaultValues() {
        val stats = UserStats()
        
        assertEquals(0.0, stats.totalDistanceKm, 0.001)
        assertEquals(0, stats.totalRuns)
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.longestStreak)
        assertEquals(0, stats.friendsCount)
        assertEquals(0, stats.challengesCompleted)
        assertEquals(0, stats.challengesWon)
        assertEquals(1, stats.monsterLevel)
        assertEquals(100f, stats.monsterHappiness, 0.001f)
        assertEquals(0, stats.weeklyGoalsCompleted)
        assertEquals(0.0, stats.longestSingleRunKm, 0.001)
    }

    @Test
    fun userStats_customValues() {
        val stats = UserStats(
            totalDistanceKm = 150.5,
            totalRuns = 25,
            currentStreak = 7,
            longestStreak = 14,
            friendsCount = 10,
            challengesCompleted = 5,
            challengesWon = 3,
            monsterLevel = 5,
            monsterHappiness = 85f,
            weeklyGoalsCompleted = 8,
            longestSingleRunKm = 21.1
        )
        
        assertEquals(150.5, stats.totalDistanceKm, 0.001)
        assertEquals(25, stats.totalRuns)
        assertEquals(7, stats.currentStreak)
        assertEquals(14, stats.longestStreak)
        assertEquals(10, stats.friendsCount)
        assertEquals(5, stats.challengesCompleted)
        assertEquals(3, stats.challengesWon)
        assertEquals(5, stats.monsterLevel)
        assertEquals(85f, stats.monsterHappiness, 0.001f)
        assertEquals(8, stats.weeklyGoalsCompleted)
        assertEquals(21.1, stats.longestSingleRunKm, 0.001)
    }

    @Test
    fun userStats_partialValues() {
        val stats = UserStats(
            totalDistanceKm = 50.0,
            totalRuns = 10
        )
        
        assertEquals(50.0, stats.totalDistanceKm, 0.001)
        assertEquals(10, stats.totalRuns)
        assertEquals(0, stats.currentStreak)
        assertEquals(1, stats.monsterLevel)
    }

    @Test
    fun userStats_equality() {
        val stats1 = UserStats(totalDistanceKm = 100.0, totalRuns = 20)
        val stats2 = UserStats(totalDistanceKm = 100.0, totalRuns = 20)
        
        assertEquals(stats1, stats2)
    }

    @Test
    fun userStats_inequality() {
        val stats1 = UserStats(totalDistanceKm = 100.0, totalRuns = 20)
        val stats2 = UserStats(totalDistanceKm = 100.0, totalRuns = 21)
        
        assertNotEquals(stats1, stats2)
    }

    @Test
    fun userStats_copy() {
        val original = UserStats(totalDistanceKm = 100.0, totalRuns = 20)
        val copied = original.copy(totalRuns = 25)
        
        assertEquals(100.0, copied.totalDistanceKm, 0.001)
        assertEquals(25, copied.totalRuns)
        assertEquals(20, original.totalRuns)
    }
}



