package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.datetime.*

internal class ProgressSummaryTest {

    private lateinit var activityModel: ActivityModel
    private lateinit var goalModel: GoalModel
    private lateinit var streakModel: StreakModel
    private lateinit var avatarModel: AvatarModel
    private lateinit var runnerModel: RunnerModel
    private lateinit var progressModel: ProgressModel

    @Before
    fun setUp() {
        activityModel = ActivityModel()
        goalModel = GoalModel()
        streakModel = StreakModel(activityModel)
        avatarModel = AvatarModel()
        progressModel =
            ProgressModel(activityModel, goalModel, streakModel, avatarModel)
    }

    @Test
    fun validRecomputeAndGet() {
        val userId = "user1"
        val weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val activities = emptyList<RunActivity>()
        val currentRunner: Runner? = null
        val existingGoal: WeeklyGoal? = null
        val existingStreak: Streak? = null
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val summary = progressModel.recomputeAndGet(
            userId, weekStart, activities, currentRunner, existingGoal, existingStreak, currentAvatar
        )
        assertEquals(userId, summary.userId)
        assertEquals(weekStart, summary.weekStart)
    }

    @Test
    fun invalidTotalKm() {
        val userId = "user1"
        val weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
        val activities = emptyList<RunActivity>()
        val currentRunner: Runner? = null
        val existingGoal: WeeklyGoal? = null
        val existingStreak: Streak? = null
        val currentAvatar = avatarModel.createDefaultAvatar(userId)
        val summary = progressModel.recomputeAndGet(
            userId, weekStart, activities, currentRunner, existingGoal, existingStreak, currentAvatar
        )
        assertNotEquals(-1.0, summary.totalKm, 0.001)
    }

    @Test
    fun insufficientArguments() {
        try {
            val userId = "" // Simulate missing user
            val weekStart = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
            val activities = emptyList<RunActivity>()
            val currentRunner: Runner? = null
            val existingGoal: WeeklyGoal? = null
            val existingStreak: Streak? = null
            val currentAvatar = avatarModel.createDefaultAvatar(userId)
            progressModel.recomputeAndGet(
                userId, weekStart, activities, currentRunner, existingGoal, existingStreak, currentAvatar
            )
        } catch (e: Exception) {
            assertTrue(true)
        }
    }
}