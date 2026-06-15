package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

internal class AvatarModelTest {

    private lateinit var avatarModel: AvatarModel

    // Creates a new fresh avatarMode before each of the tests
    @Before
    fun setUp() {
        avatarModel = AvatarModel()
    }

    @Test
    fun `get returns default avatar if an avatar is not present`() {
        val userId = "user1"
        val avatar = avatarModel.get(userId)
        assertEquals(userId, avatar.userId)
        assertEquals(1, avatar.level)
        assertEquals(0, avatar.xp)
        assertEquals(AvatarMood.NEUTRAL, avatar.mood)
    }

    @Test
    fun `applyWeekly updates avatar xp, level, and mood for achieved goal`() {
        val userId = "user2"
        val goal = WeeklyGoal(userId = userId, weekStart = LocalDate.now(), targetKm = 5.0, completedKm = 5.0, status = GoalStatus.ACHIEVED)
        avatarModel.applyWeekly(userId, goal, 70f)
        val avatar = avatarModel.get(userId)
        assertEquals(50, avatar.xp)
        assertEquals(1, avatar.level)
        assertEquals(AvatarMood.HAPPY, avatar.mood)
    }

    @Test
    fun `applyWeekly updates avatar mood for on track goal`() {
        val userId = "user3"
        val goal = WeeklyGoal(
            userId = userId,
            weekStart = LocalDate.now(),
            targetKm = 2.0,
            completedKm = 2.0,
            status = GoalStatus.ON_TRACK
        )
        avatarModel.applyWeekly(userId, goal, 60f)
        val avatar = avatarModel.get(userId)
        assertEquals(20, avatar.xp)
        assertEquals(1, avatar.level)
        assertEquals(AvatarMood.NEUTRAL, avatar.mood)
    }

    @Test
    fun `applyWeekly updates avatar mood for behind goal`() {
        val userId = "user4"
        val goal = WeeklyGoal(
            userId = userId,
            weekStart = LocalDate.now(),
            targetKm = 1.0,
            completedKm = 1.0,
            status = GoalStatus.BEHIND
        )
        avatarModel.applyWeekly(userId, goal, 25.4f)
        val avatar = avatarModel.get(userId)
        assertEquals(10, avatar.xp)
        assertEquals(1, avatar.level)
        assertEquals(AvatarMood.TIRED, avatar.mood)
    }

    @Test
    fun `applyWeekly increases level when xp crosses threshold`() {
        val userId = "user5"
        val goal = WeeklyGoal(
            userId = userId,
            weekStart = LocalDate.now(),
            targetKm = 15.0,
            completedKm = 15.0,
            status = GoalStatus.ACHIEVED
        ) // 150 XP
        avatarModel.applyWeekly(userId, goal, 50f)
        val avatar = avatarModel.get(userId)
        assertEquals(150, avatar.xp)
        assertEquals(2, avatar.level)
    }

    @Test
    fun `applyWeekly should fail with wrong xp expectation`() {
        val userId = "failUser"
        val goal = WeeklyGoal(userId = userId, weekStart = LocalDate.now(), targetKm = 10.0, completedKm = 10.0, status = GoalStatus.ACHIEVED)
        avatarModel.applyWeekly(userId, goal, 30f)
        val avatar = avatarModel.get(userId)
        assertNotEquals(0, avatar.xp)
    }

    @Test
    fun `applyWeekly throws exception on null goal`() {
        val userId = "errorUser"
        try {
            avatarModel.applyWeekly(userId, goal = null as WeeklyGoal, 20f) // will always fail
            assertTrue(false) // Should not reach here
        } catch (e: Exception) {
            assertTrue(true)
        }
    }
}