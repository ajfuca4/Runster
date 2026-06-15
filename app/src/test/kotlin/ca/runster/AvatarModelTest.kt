package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.datetime.*

internal class AvatarModelTest {

    private lateinit var avatarModel: AvatarModel

    @Before
    fun setUp() {
        avatarModel = AvatarModel()
    }

    @Test
    fun `createDefaultAvatar returns default avatar`() {
        val userId = "user1"
        val avatar = avatarModel.createDefaultAvatar(userId)
        assertEquals(userId, avatar.userId)
        assertEquals(1, avatar.level)
        assertEquals(0, avatar.xp)
        assertEquals(AvatarMood.NEUTRAL, avatar.mood)
    }

    @Test
    fun `applyWeeklyProgress updates avatar xp, level, and mood for achieved goal`() {
        val userId = "user2"
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val goal = WeeklyGoal(userId = userId, weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date, targetKm = 5.0, completedKm = 5.0, status = GoalStatus.ACHIEVED)
        val avatar = avatarModel.applyWeeklyProgress(currentAvatar, goal, 70f)
        assertEquals(50, avatar.xp)
        assertEquals(1, avatar.level)
        assertEquals(AvatarMood.HAPPY, avatar.mood)
    }

    @Test
    fun `applyWeeklyProgress updates avatar mood for on track goal`() {
        val userId = "user3"
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val goal = WeeklyGoal(
            userId = userId,
            weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date,
            targetKm = 2.0,
            completedKm = 2.0,
            status = GoalStatus.ON_TRACK
        )
        val avatar = avatarModel.applyWeeklyProgress(currentAvatar, goal, 60f)
        assertEquals(20, avatar.xp)
        assertEquals(1, avatar.level)
        assertEquals(AvatarMood.NEUTRAL, avatar.mood)
    }

    @Test
    fun `applyWeeklyProgress updates avatar mood for behind goal`() {
        val userId = "user4"
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val goal = WeeklyGoal(
            userId = userId,
            weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date,
            targetKm = 1.0,
            completedKm = 1.0,
            status = GoalStatus.BEHIND
        )
        val avatar = avatarModel.applyWeeklyProgress(currentAvatar, goal, 25.4f)
        assertEquals(10, avatar.xp)
        assertEquals(1, avatar.level)
        assertEquals(AvatarMood.TIRED, avatar.mood)
    }

    @Test
    fun `applyWeeklyProgress increases level when xp crosses threshold`() {
        val userId = "user5"
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val goal = WeeklyGoal(
            userId = userId,
            weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date,
            targetKm = 15.0,
            completedKm = 15.0,
            status = GoalStatus.ACHIEVED
        ) // 150 XP
        val avatar = avatarModel.applyWeeklyProgress(currentAvatar, goal, 50f)
        assertEquals(150, avatar.xp)
        assertEquals(2, avatar.level)
    }

    @Test
    fun `applyWeeklyProgress should update xp correctly`() {
        val userId = "failUser"
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val goal = WeeklyGoal(userId = userId, weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date, targetKm = 10.0, completedKm = 10.0, status = GoalStatus.ACHIEVED)
        val avatar = avatarModel.applyWeeklyProgress(currentAvatar, goal, 30f)
        assertNotEquals(0, avatar.xp)
    }

    @Test
    fun `applyWeeklyProgress accumulates xp from multiple weeks`() {
        val userId = "user6"
        var currentAvatar = avatarModel.createDefaultAvatar(userId)
        val goal1 = WeeklyGoal(userId = userId, weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date, targetKm = 5.0, completedKm = 5.0, status = GoalStatus.ACHIEVED)
        
        // Apply first week
        currentAvatar = avatarModel.applyWeeklyProgress(currentAvatar, goal1, 70f)
        assertEquals(50, currentAvatar.xp)
        
        // Apply second week
        val goal2 = WeeklyGoal(userId = userId, weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date, targetKm = 5.0, completedKm = 5.0, status = GoalStatus.ACHIEVED)
        val finalAvatar = avatarModel.applyWeeklyProgress(currentAvatar, goal2, 70f)
        assertEquals(100, finalAvatar.xp)
    }
}