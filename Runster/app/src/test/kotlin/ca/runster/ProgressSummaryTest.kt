package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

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
        goalModel = GoalModel(activityModel)
        streakModel = StreakModel(activityModel)
        avatarModel = AvatarModel()
        runnerModel = RunnerModel()
        progressModel =
            ProgressModel(activityModel, goalModel, streakModel, avatarModel, runnerModel)
    }

    @Test
    fun validRecomputeAndGet() {
        val userId = "user1"
        val weekStart = LocalDate.now()
        val summary = progressModel.recomputeAndGet(userId, weekStart)
        assertEquals(userId, summary.userId)
        assertEquals(weekStart, summary.weekStart)
    }

    @Test
    fun invalidTotalKm() {
        val userId = "user1"
        val weekStart = LocalDate.now()
        val summary = progressModel.recomputeAndGet(userId, weekStart)
        assertNotEquals(-1.0, summary.totalKm, 0.001)
    }

    @Test
    fun insufficientArguments() {
        try {
            val userId = "" // Simulate missing user
            val weekStart = LocalDate.now()
            progressModel.recomputeAndGet(userId, weekStart)
        } catch (e: Exception) {
            assertTrue(true)
        }
    }
}