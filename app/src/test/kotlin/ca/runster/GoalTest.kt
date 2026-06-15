package ca.runster

import ca.runster.domain.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.datetime.*


internal class GoalTest {

    private lateinit var activityModel: ActivityModel
    private lateinit var goalModel: GoalModel
    private val userId1 = "ABC123"
    private val userId2 = "DEF456"
    private val weekStart1 = LocalDate(2025, 10, 6)
    private val weekStart2 = LocalDate(2025, 10, 13)


    @Before
    fun testSetup() {
        activityModel = ActivityModel()
        goalModel = GoalModel()
    }

    // Business logic tests for createOrUpdateGoal
    @Test
    fun createOrUpdateGoal_createsNewGoal() {
        val result = goalModel.createOrUpdateGoal(null, userId1, weekStart1, 20.0)
        
        assertNotNull(result)
        assertEquals(20.0, result.targetKm, 0.001)
        assertEquals(GoalStatus.BEHIND, result.status)
    }

    @Test
    fun createOrUpdateGoal_updatesExisting() {
        val existing = goalModel.createDefaultGoal(userId1, weekStart1).copy(targetKm = 10.0)
        val updated = goalModel.createOrUpdateGoal(existing, userId1, weekStart1, 25.0)
        
        assertEquals(25.0, updated.targetKm, 0.001)
    }

    @Test
    fun createOrUpdateGoal_validatesNegativeGoal() {
        val result = goalModel.createOrUpdateGoal(null, userId1, weekStart1, -5.0)
        assertEquals(0.01, result.targetKm, 0.001)
    }

    @Test
    fun createOrUpdateGoal_validatesZeroGoal() {
        val result = goalModel.createOrUpdateGoal(null, userId1, weekStart1, 0.0)
        assertEquals(0.01, result.targetKm, 0.001)
    }

    @Test
    fun createOrUpdateGoal_validatesSmallGoal() {
        val result = goalModel.createOrUpdateGoal(null, userId1, weekStart1, 0.00001)
        assertEquals(0.01, result.targetKm, 0.001)
    }

    @Test
    fun createOrUpdateGoal_allowsLargeGoal() {
        val result = goalModel.createOrUpdateGoal(null, userId1, weekStart1, 40000000000000000000000000000000000000000000000000.0)
        assertEquals(40000000000000000000000000000000000000000000000000.0, result.targetKm, 0.001)
    }

    @Test
    fun createOrUpdateGoal_allowsDecimalGoal() {
        val result = goalModel.createOrUpdateGoal(null, userId1, weekStart1, 5.2)
        assertEquals(5.2, result.targetKm, 0.001)
    }

    // Business logic tests for recomputeGoal
    @Test
    fun recomputeGoal_achievedStatus() {
        val existing = goalModel.createDefaultGoal(userId1, weekStart1).copy(targetKm = 10.0)
        val completedKm = 12.0
        
        val result = goalModel.recomputeGoal(existing, userId1, weekStart1, completedKm, 10.0)

        assertNotNull(result)
        assertEquals(GoalStatus.ACHIEVED, result.status)
        assertEquals(12.0, result.completedKm, 0.001)
        assertEquals(10.0, result.targetKm, 0.001)
    }

    @Test
    fun recomputeGoal_onTrackStatus() {
        val existing = goalModel.createDefaultGoal(userId1, weekStart1).copy(targetKm = 10.0)
        val completedKm = 7.0
        
        val result = goalModel.recomputeGoal(existing, userId1, weekStart1, completedKm, 10.0)

        assertNotNull(result)
        assertEquals(GoalStatus.ON_TRACK, result.status)
        assertEquals(7.0, result.completedKm, 0.001)
        assertEquals(10.0, result.targetKm, 0.001)
    }

    @Test
    fun recomputeGoal_behindStatus() {
        val existing = goalModel.createDefaultGoal(userId1, weekStart1).copy(targetKm = 10.0)
        val completedKm = 6.9
        
        val result = goalModel.recomputeGoal(existing, userId1, weekStart1, completedKm, 10.0)

        assertNotNull(result)
        assertEquals(GoalStatus.BEHIND, result.status)
        assertEquals(6.9, result.completedKm, 0.001)
        assertEquals(10.0, result.targetKm, 0.001)
    }
    
    // Business logic tests for calculateStatus
    @Test
    fun calculateStatus_achieved() {
        val status = goalModel.calculateStatus(10.0, 10.0)
        assertEquals(GoalStatus.ACHIEVED, status)
    }
    
    @Test
    fun calculateStatus_onTrack() {
        val status = goalModel.calculateStatus(7.0, 10.0)
        assertEquals(GoalStatus.ON_TRACK, status)
    }
    
    @Test
    fun calculateStatus_behind() {
        val status = goalModel.calculateStatus(6.9, 10.0)
        assertEquals(GoalStatus.BEHIND, status)
    }
    
    // Helper function to create test run activities
    private fun createRunActivity(
        id: String,
        userId: String,
        date: LocalDate,
        distanceKm: Double = 5.0
    ): RunActivity {
        return RunActivity(
            id = id,
            userId = userId,
            source = ActivitySource.STRAVA,
            startTimeUtc = date.atStartOfDayIn(TimeZone.UTC),
            distanceKm = distanceKm,
            movingTimeMin = 30
        )
    }
}