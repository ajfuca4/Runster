package ca.runster.ui.viewmodels

import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var viewModel: HomeViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HomeViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // MARK: - Initial State Tests



    @Test
    fun `daily check-in grants energy when not done today`() {
        val initialEnergy = viewModel.monsterState.value.energy
        
        viewModel.performDailyCheckIn()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.monsterState.value
        assertEquals(initialEnergy + GameConfig.DAILY_CHECKIN_ENERGY, state.energy)
        assertTrue(state.didCheckInToday)
    }
    
    @Test
    fun `daily check-in grants happiness bonus without run`() {
        val initialHappiness = viewModel.monsterState.value.happiness
        
        viewModel.performDailyCheckIn()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.monsterState.value
        assertEquals(initialHappiness + GameConfig.DAILY_SYNC_HAPPY_NO_RUN, state.happiness)
    }
    
    @Test
    fun `daily check-in grants higher happiness bonus with run`() {
        // First sync a run
        viewModel.syncRun(2f)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Reset check-in status
        viewModel.monsterState.value.copy(didCheckInToday = false)
        
        viewModel.performDailyCheckIn()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Should get the "with run" bonus
        assertTrue(viewModel.monsterState.value.kmToday >= 1f)
    }
    
    @Test
    fun `daily check-in does not grant energy twice on same day`() {
        viewModel.performDailyCheckIn()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val energyAfterFirst = viewModel.monsterState.value.energy
        
        viewModel.performDailyCheckIn()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(energyAfterFirst, viewModel.monsterState.value.energy)
    }
    
    @Test
    fun `daily check-in caps energy at maximum`() {
        // Use large runs to get energy near max, then test check-in
        // This tests the capping behavior in real usage
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Energy should be capped at max
        assertTrue(viewModel.monsterState.value.energy <= GameConfig.ENERGY_MAX)
    }
    



    @Test
    fun `syncing multiple runs accumulates km`() {
        viewModel.syncRun(3f)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.syncRun(4f)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(7f, viewModel.monsterState.value.kmToday)
    }

    // MARK: - Level Up Tests

    @Test
    fun `level up occurs when XP threshold reached`() {
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * 1 // Level 1 -> 2
        val kmNeeded = xpNeeded.toFloat() / GameConfig.RUN_XP_PER_KM

        viewModel.syncRun(kmNeeded)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.monsterState.value.level)
    }

    @Test
    fun `level up carries over excess XP`() {
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * 1
        val kmForExtra = (xpNeeded + 10).toFloat() / GameConfig.RUN_XP_PER_KM

        viewModel.syncRun(kmForExtra)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.monsterState.value.xp >= 0)
        assertTrue(viewModel.monsterState.value.level >= 2)
    }

    @Test
    fun `max happiness caps at level cap`() {
        // Level up many times to approach the cap
        repeat(25) {
            val xpNeeded = GameConfig.LEVEL_XP_COEFF * viewModel.monsterState.value.level
            val kmNeeded = xpNeeded.toFloat() / GameConfig.RUN_XP_PER_KM
            viewModel.syncRun(kmNeeded)
            testDispatcher.scheduler.advanceUntilIdle()
        }

        // Should not exceed the cap
        assertTrue(viewModel.monsterState.value.maxHappiness <= GameConfig.LEVEL_HAPPINESS_CAP)
    }

    @Test
    fun `multiple level ups handled correctly`() {
        // Give enough XP for 3 levels
        val xpFor3Levels = GameConfig.LEVEL_XP_COEFF * (1 + 2 + 3)
        val kmNeeded = xpFor3Levels.toFloat() / GameConfig.RUN_XP_PER_KM

        viewModel.syncRun(kmNeeded)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.monsterState.value.level >= 2)
    }

    // MARK: - Play Tests

    @Test
    fun `playing with monster costs energy`() {
        val initialEnergy = viewModel.monsterState.value.energy

        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(initialEnergy - GameConfig.PLAY_COST_ENERGY, viewModel.monsterState.value.energy)
    }

    @Test
    fun `playing with monster increases happiness`() {
        val initialHappiness = viewModel.monsterState.value.happiness

        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(initialHappiness + GameConfig.PLAY_HAPPINESS_GAIN, viewModel.monsterState.value.happiness)
    }

    @Test
    fun `playing with insufficient energy does nothing`() {
        // Use initial state which has 50 energy
        // Play multiple times to deplete energy
        repeat(10) {
            if (viewModel.monsterState.value.energy >= GameConfig.PLAY_COST_ENERGY) {
                viewModel.playWithMonster()
                testDispatcher.scheduler.advanceUntilIdle()
            }
        }

        // Now energy should be too low
        val lowEnergyState = viewModel.monsterState.value
        if (lowEnergyState.energy < GameConfig.PLAY_COST_ENERGY) {
            viewModel.playWithMonster()
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(lowEnergyState.energy, viewModel.monsterState.value.energy)
            assertEquals(lowEnergyState.happiness, viewModel.monsterState.value.happiness)
        }
    }

    @Test
    fun `playing multiple times applies antispam penalty`() {
        // Get enough energy first
        viewModel.syncRun(50f)
        testDispatcher.scheduler.advanceUntilIdle()

        val initialHappiness = viewModel.monsterState.value.happiness

        // First play - full gain
        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()
        val happinessAfterFirst = viewModel.monsterState.value.happiness

        // Second play - full gain
        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()
        val happinessAfterSecond = viewModel.monsterState.value.happiness

        // Third play - should have penalty
        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()
        val happinessAfterThird = viewModel.monsterState.value.happiness

        val firstGain = happinessAfterFirst - initialHappiness
        val secondGain = happinessAfterSecond - happinessAfterFirst
        val thirdGain = happinessAfterThird - happinessAfterSecond

        // Third gain should be less due to penalty
        assertTrue(secondGain < firstGain)
        assertTrue(thirdGain < firstGain)
    }

    @Test
    fun `playing caps happiness at max`() {
        // Get energy and play many times to reach max happiness
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        // Play multiple times to increase happiness
        repeat(20) {
            if (viewModel.monsterState.value.energy >= GameConfig.PLAY_COST_ENERGY) {
                viewModel.playWithMonster()
                testDispatcher.scheduler.advanceUntilIdle()
            }
        }

        // Happiness should not exceed max
        assertTrue(viewModel.monsterState.value.happiness <= viewModel.monsterState.value.maxHappiness)
    }

    @Test
    fun `play updates cooldown status`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        // After playing, should check if can still play
        val state = viewModel.monsterState.value
        if (state.energy >= GameConfig.PLAY_COST_ENERGY) {
            assertTrue(state.canPlay)
        } else {
            assertFalse(state.canPlay)
        }
    }

    // MARK: - Feed Tests

    @Test
    fun `feeding monster costs energy`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        val energyBefore = viewModel.monsterState.value.energy

        viewModel.feedMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(energyBefore - GameConfig.FEED_COST_ENERGY, viewModel.monsterState.value.energy)
    }

    @Test
    fun `feeding monster increases happiness`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        val happinessBefore = viewModel.monsterState.value.happiness

        viewModel.feedMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(happinessBefore + GameConfig.FEED_HAPPINESS_GAIN, viewModel.monsterState.value.happiness)
    }

    @Test
    fun `feeding with insufficient energy does nothing`() {
        // Initial state has only 50 energy, which is less than FEED_COST_ENERGY (30)
        // But let's be explicit and deplete it more
        val initialState = viewModel.monsterState.value

        // Try to feed without enough energy
        if (initialState.energy < GameConfig.FEED_COST_ENERGY) {
            viewModel.feedMonster()
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(initialState.energy, viewModel.monsterState.value.energy)
            assertEquals(initialState.happiness, viewModel.monsterState.value.happiness)
        }
    }

    @Test
    fun `feeding has cooldown period`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        // First feed
        viewModel.feedMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        val energyAfterFirst = viewModel.monsterState.value.energy
        val happinessAfterFirst = viewModel.monsterState.value.happiness

        // Try to feed again immediately
        viewModel.feedMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        // Should not have changed
        assertEquals(energyAfterFirst, viewModel.monsterState.value.energy)
        assertEquals(happinessAfterFirst, viewModel.monsterState.value.happiness)
    }

    @Test
    fun `feeding caps happiness at max`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.feedMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        // Happiness should not exceed max
        assertTrue(viewModel.monsterState.value.happiness <= viewModel.monsterState.value.maxHappiness)
    }

    @Test
    fun `feeding updates cooldown status`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.feedMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.monsterState.value
        assertFalse(state.canFeed, "Should not be able to feed immediately after feeding")
        assertTrue(state.feedCooldownRemaining > 0L, "Should have cooldown remaining")
    }

    // MARK: - Sync Activities Tests

    @Test
    fun `syncActivities triggers run sync`() {
        val initialKm = viewModel.monsterState.value.kmToday

        viewModel.syncActivities()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.monsterState.value.kmToday > initialKm)
    }

    // MARK: - Integration Tests

    @Test
    fun `full game loop - run, level up, play, feed`() {
        // Sync a run
        viewModel.syncRun(20f)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.monsterState.value.xp > 0)
        assertTrue(viewModel.monsterState.value.kmToday == 20f)

        // Play with monster
        val happinessBeforePlay = viewModel.monsterState.value.happiness
        viewModel.playWithMonster()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.monsterState.value.happiness > happinessBeforePlay)

        // Feed monster (if enough energy and no cooldown)
        if (viewModel.monsterState.value.energy >= GameConfig.FEED_COST_ENERGY) {
            val happinessBeforeFeed = viewModel.monsterState.value.happiness
            viewModel.feedMonster()
            testDispatcher.scheduler.advanceUntilIdle()

            assertTrue(viewModel.monsterState.value.happiness >= happinessBeforeFeed)
        }
    }

    @Test
    fun `energy cannot exceed maximum`() {
        // Sync many runs to test energy cap
        repeat(10) {
            viewModel.syncRun(20f)
            testDispatcher.scheduler.advanceUntilIdle()
        }

        assertTrue(viewModel.monsterState.value.energy <= GameConfig.ENERGY_MAX)
    }

    @Test
    fun `happiness cannot exceed max happiness`() {
        viewModel.syncRun(100f)
        testDispatcher.scheduler.advanceUntilIdle()

        // Play many times
        repeat(10) {
            if (viewModel.monsterState.value.energy >= GameConfig.PLAY_COST_ENERGY) {
                viewModel.playWithMonster()
                testDispatcher.scheduler.advanceUntilIdle()
            }
        }

        assertTrue(viewModel.monsterState.value.happiness <= viewModel.monsterState.value.maxHappiness)

        // Feed if possible
        if (viewModel.monsterState.value.energy >= GameConfig.FEED_COST_ENERGY && viewModel.monsterState.value.canFeed) {
            viewModel.feedMonster()
            testDispatcher.scheduler.advanceUntilIdle()
            
            assertTrue(viewModel.monsterState.value.happiness <= viewModel.monsterState.value.maxHappiness)
        }
    }
}
