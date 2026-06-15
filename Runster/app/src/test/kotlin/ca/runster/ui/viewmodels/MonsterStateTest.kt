package ca.runster.ui.viewmodels

import ca.runster.domain.AvatarMood
import org.junit.Test
import kotlin.test.assertEquals

class MonsterStateTest {
    
    // MARK: - Mood Tests
    
    @Test
    fun `mood is MISERABLE when happiness below 20`() {
        val state = MonsterState(happiness = 0f)
        assertEquals(AvatarMood.TIRED, state.mood)
        
        val state2 = MonsterState(happiness = 19f)
        assertEquals(AvatarMood.TIRED, state2.mood)
    }
    
    @Test
    fun `mood is CONTENT when happiness between 40 and 59`() {
        val state = MonsterState(happiness = 40f)
        assertEquals(AvatarMood.NEUTRAL, state.mood)
        
        val state2 = MonsterState(happiness = 50f)
        assertEquals(AvatarMood.NEUTRAL, state2.mood)
        
        val state3 = MonsterState(happiness = 59.2f)
        assertEquals(AvatarMood.NEUTRAL, state3.mood)

        val state4 = MonsterState(happiness = 60f)
        assertEquals(AvatarMood.NEUTRAL, state4.mood)
        
        val state5 = MonsterState(happiness = 65f)
        assertEquals(AvatarMood.NEUTRAL, state5.mood)
        
        val state6 = MonsterState(happiness = 69f)
        assertEquals(AvatarMood.NEUTRAL, state6.mood)
    }
    
    @Test
    fun `mood is HAPPY when happiness 70 or above`() {
        val state = MonsterState(happiness = 70f)
        assertEquals(AvatarMood.HAPPY, state.mood)
        
        val state2 = MonsterState(happiness = 72.3f)
        assertEquals(AvatarMood.HAPPY, state2.mood)
        
        val state3 = MonsterState(happiness = 84f)
        assertEquals(AvatarMood.HAPPY, state3.mood)
        
        val state4 = MonsterState(happiness = 99f)
        assertEquals(AvatarMood.HAPPY, state4.mood)

        val state5 = MonsterState(happiness = 100f)
        assertEquals(AvatarMood.HAPPY, state5.mood)
    }
    
    // MARK: - XP Calculation Tests
    
    @Test
    fun `xpToNextLevel calculated correctly for level 1`() {
        val state = MonsterState(level = 1)
        val expected = GameConfig.LEVEL_XP_COEFF * 1
        assertEquals(expected, state.xpToNextLevel)
    }
    
    @Test
    fun `xpToNextLevel calculated correctly for level 5`() {
        val state = MonsterState(level = 5)
        val expected = GameConfig.LEVEL_XP_COEFF * 5
        assertEquals(expected, state.xpToNextLevel)
    }
    
    @Test
    fun `xpToNextLevel calculated correctly for level 10`() {
        val state = MonsterState(level = 10)
        val expected = GameConfig.LEVEL_XP_COEFF * 10
        assertEquals(expected, state.xpToNextLevel)
    }
    
    @Test
    fun `xpToNextLevel increases with level`() {
        val state1 = MonsterState(level = 1)
        val state2 = MonsterState(level = 2)
        val state3 = MonsterState(level = 3)
        
        assert(state2.xpToNextLevel > state1.xpToNextLevel)
        assert(state3.xpToNextLevel > state2.xpToNextLevel)
    }
    
    // MARK: - XP Progress Tests
    
    @Test
    fun `xpProgress is 0 when no XP`() {
        val state = MonsterState(level = 1, xp = 0)
        assertEquals(0f, state.xpProgress)
    }
    
    @Test
    fun `xpProgress is 0_5 when halfway to next level`() {
        val level = 1
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * level
        val state = MonsterState(level = level, xp = xpNeeded / 2)
        assertEquals(0.5f, state.xpProgress)
    }
    
    @Test
    fun `xpProgress is 0_25 when quarter way to next level`() {
        val level = 1
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * level
        val state = MonsterState(level = level, xp = xpNeeded / 4)
        assertEquals(0.25f, state.xpProgress)
    }
    
    @Test
    fun `xpProgress is 0_75 when three quarters to next level`() {
        val level = 1
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * level
        val state = MonsterState(level = level, xp = (xpNeeded * 0.75f).toInt())
        assertEquals(0.75f, state.xpProgress)
    }
    
    @Test
    fun `xpProgress approaches 1 as XP approaches next level`() {
        val level = 1
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * level
        val state = MonsterState(level = level, xp = xpNeeded - 1)
        assert(state.xpProgress > 0.99f)
        assert(state.xpProgress < 1f)
    }
    
    @Test
    fun `xpProgress calculated correctly for higher levels`() {
        val level = 5
        val xpNeeded = GameConfig.LEVEL_XP_COEFF * level
        val state = MonsterState(level = level, xp = xpNeeded / 2)
        assertEquals(0.5f, state.xpProgress)
    }
    
    // MARK: - Default State Tests
    
    @Test
    fun `default state has level 1`() {
        val state = MonsterState()
        assertEquals(1, state.level)
    }
    
    @Test
    fun `default state has 0 XP`() {
        val state = MonsterState()
        assertEquals(0, state.xp)
    }
    
    @Test
    fun `default state has 50 energy`() {
        val state = MonsterState()
        assertEquals(50, state.energy)
    }
    
    @Test
    fun `default state has base max happiness`() {
        val state = MonsterState()
        assertEquals(GameConfig.HAPPINESS_MAX_BASE, state.maxHappiness)
    }
    
    @Test
    fun `default state is not connected to Strava`() {
        val state = MonsterState()
        assertEquals(false, state.isStravaConnected)
    }
    
    @Test
    fun `default state has 0 km today`() {
        val state = MonsterState()
        assertEquals(0f, state.kmToday)
    }
    
    @Test
    fun `default state has empty play history`() {
        val state = MonsterState()
        assertEquals(emptyList(), state.playHistory)
    }
    
    @Test
    fun `default state can play`() {
        val state = MonsterState()
        assertEquals(true, state.canPlay)
    }
    
    @Test
    fun `default state can feed`() {
        val state = MonsterState()
        assertEquals(true, state.canFeed)
    }
    
    @Test
    fun `default state has no feed cooldown`() {
        val state = MonsterState()
        assertEquals(0L, state.feedCooldownRemaining)
    }
    
    // MARK: - State Copy Tests
    
    @Test
    fun `state copy with modified happiness updates mood`() {
        val state = MonsterState(happiness = 50f)
        assertEquals(AvatarMood.NEUTRAL, state.mood)
        
        val happyState = state.copy(happiness = 85f)
        assertEquals(AvatarMood.HAPPY, happyState.mood)
    }
    
    @Test
    fun `state copy with modified level updates xpToNextLevel`() {
        val state = MonsterState(level = 1)
        val xpNeeded1 = state.xpToNextLevel
        
        val state2 = state.copy(level = 2)
        val xpNeeded2 = state2.xpToNextLevel
        
        assert(xpNeeded2 > xpNeeded1)
    }
    
    @Test
    fun `state copy with modified XP updates xpProgress`() {
        val state = MonsterState(level = 1, xp = 0)
        assertEquals(0f, state.xpProgress)
        
        val xpNeeded = state.xpToNextLevel
        val progressState = state.copy(xp = xpNeeded / 2)
        assertEquals(0.5f, progressState.xpProgress)
    }
}
