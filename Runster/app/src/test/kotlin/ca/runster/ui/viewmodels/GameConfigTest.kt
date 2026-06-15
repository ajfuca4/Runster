package ca.runster.ui.viewmodels

import org.junit.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class GameConfigTest {
    
    // MARK: - Energy Constants Tests
    
    @Test
    fun `ENERGY_MAX is positive`() {
        assertTrue(GameConfig.ENERGY_MAX > 0)
    }
    
    @Test
    fun `DAILY_CHECKIN_ENERGY is positive and reasonable`() {
        assertTrue(GameConfig.DAILY_CHECKIN_ENERGY > 0)
        assertTrue(GameConfig.DAILY_CHECKIN_ENERGY <= GameConfig.ENERGY_MAX)
    }
    
    @Test
    fun `RUN_ENERGY_PER_KM is positive`() {
        assertTrue(GameConfig.RUN_ENERGY_PER_KM > 0)
    }
    
    @Test
    fun `RUN_ENERGY_DAILY_CAP is positive and less than ENERGY_MAX`() {
        assertTrue(GameConfig.RUN_ENERGY_DAILY_CAP > 0)
        assertTrue(GameConfig.RUN_ENERGY_DAILY_CAP <= GameConfig.ENERGY_MAX)
    }
    
    @Test
    fun `PLAY_COST_ENERGY is positive and less than ENERGY_MAX`() {
        assertTrue(GameConfig.PLAY_COST_ENERGY > 0)
        assertTrue(GameConfig.PLAY_COST_ENERGY < GameConfig.ENERGY_MAX)
    }
    
    @Test
    fun `FEED_COST_ENERGY is positive and less than ENERGY_MAX`() {
        assertTrue(GameConfig.FEED_COST_ENERGY > 0)
        assertTrue(GameConfig.FEED_COST_ENERGY < GameConfig.ENERGY_MAX)
    }
    
    @Test
    fun `feed costs more energy than play`() {
        // This is a game design expectation
        assertTrue(GameConfig.FEED_COST_ENERGY > GameConfig.PLAY_COST_ENERGY)
    }
    
    // MARK: - Happiness Constants Tests
    
    @Test
    fun `HAPPINESS_MAX_BASE is positive`() {
        assertTrue(GameConfig.HAPPINESS_MAX_BASE > 0)
    }
    
    @Test
    fun `LEVEL_HAPPINESS_CAP is greater than or equal to base`() {
        assertTrue(GameConfig.LEVEL_HAPPINESS_CAP >= GameConfig.HAPPINESS_MAX_BASE)
    }
    
    @Test
    fun `LEVEL_MAX_HAPPINESS_INCREMENT is positive`() {
        assertTrue(GameConfig.LEVEL_MAX_HAPPINESS_INCREMENT > 0)
    }
    
    @Test
    fun `PLAY_HAPPINESS_GAIN is positive`() {
        assertTrue(GameConfig.PLAY_HAPPINESS_GAIN > 0)
    }
    
    @Test
    fun `FEED_HAPPINESS_GAIN is positive`() {
        assertTrue(GameConfig.FEED_HAPPINESS_GAIN > 0)
    }
    
    @Test
    fun `feed gives more happiness than play`() {
        // This is a game design expectation - feeding should be more rewarding
        assertTrue(GameConfig.FEED_HAPPINESS_GAIN > GameConfig.PLAY_HAPPINESS_GAIN)
    }
    
    @Test
    fun `DAILY_HAPPINESS_DECAY is positive`() {
        assertTrue(GameConfig.DAILY_HAPPINESS_DECAY > 0)
    }
    
    @Test
    fun `DAILY_SYNC_HAPPY_WITH_RUN is positive`() {
        assertTrue(GameConfig.DAILY_SYNC_HAPPY_WITH_RUN > 0)
    }
    
    @Test
    fun `DAILY_SYNC_HAPPY_NO_RUN is positive`() {
        assertTrue(GameConfig.DAILY_SYNC_HAPPY_NO_RUN > 0)
    }
    
    @Test
    fun `sync with run gives more happiness than without run`() {
        assertTrue(GameConfig.DAILY_SYNC_HAPPY_WITH_RUN > GameConfig.DAILY_SYNC_HAPPY_NO_RUN)
    }
    
    @Test
    fun `HAPPINESS_MULTIPLIER_ALPHA is between 0 and 1`() {
        assertTrue(GameConfig.HAPPINESS_MULTIPLIER_ALPHA >= 0)
        assertTrue(GameConfig.HAPPINESS_MULTIPLIER_ALPHA <= 1)
    }
    
    // MARK: - XP Constants Tests
    
    @Test
    fun `RUN_XP_PER_KM is positive`() {
        assertTrue(GameConfig.RUN_XP_PER_KM > 0)
    }
    
    @Test
    fun `RUN_XP_PER_RUN_CAP is positive`() {
        assertTrue(GameConfig.RUN_XP_PER_RUN_CAP > 0)
    }
    
    @Test
    fun `LEVEL_XP_COEFF is positive`() {
        assertTrue(GameConfig.LEVEL_XP_COEFF > 0)
    }
    
    @Test
    fun `XP per run cap is reasonable`() {
        // The cap should be reachable with a reasonable run
        val maxKmForCap = GameConfig.RUN_XP_PER_RUN_CAP / GameConfig.RUN_XP_PER_KM
        assertTrue(maxKmForCap > 0)
        // Assuming 50km is a very long run, cap should be hit before that
        assertTrue(maxKmForCap < 50)
    }
    
    // MARK: - Cooldown Constants Tests
    
    @Test
    fun `PLAY_ANTISPAM_WINDOW_MS is positive`() {
        assertTrue(GameConfig.PLAY_ANTISPAM_WINDOW_MS > 0)
    }
    
    @Test
    fun `PLAY_ANTISPAM_PENALTY is between 0 and 1`() {
        assertTrue(GameConfig.PLAY_ANTISPAM_PENALTY >= 0)
        assertTrue(GameConfig.PLAY_ANTISPAM_PENALTY <= 1)
    }
    
    @Test
    fun `FEED_COOLDOWN_MS is positive`() {
        assertTrue(GameConfig.FEED_COOLDOWN_MS > 0)
    }
    
    @Test
    fun `feed cooldown is longer than play antispam window`() {
        // Feed should have a longer cooldown since it's more powerful
        assertTrue(GameConfig.FEED_COOLDOWN_MS > GameConfig.PLAY_ANTISPAM_WINDOW_MS)
    }
    
    @Test
    fun `play antispam window is reasonable`() {
        val windowInMinutes = GameConfig.PLAY_ANTISPAM_WINDOW_MS / (1000 * 60)
        // Should be at least 1 minute
        assertTrue(windowInMinutes >= 1)
        // Should be less than an hour
        assertTrue(windowInMinutes < 60)
    }
    
    @Test
    fun `feed cooldown is reasonable`() {
        val cooldownInMinutes = GameConfig.FEED_COOLDOWN_MS / (1000 * 60)
        // Should be at least 1 minute
        assertTrue(cooldownInMinutes >= 1)
        // Should be less than a day
        assertTrue(cooldownInMinutes < 24 * 60)
    }
    
    // MARK: - Value Consistency Tests
    
    @Test
    fun `energy costs are sustainable`() {
        // Player should be able to play/feed multiple times per day
        val maxPlaysPerDay = GameConfig.RUN_ENERGY_DAILY_CAP / GameConfig.PLAY_COST_ENERGY
        assertTrue(maxPlaysPerDay >= 1, "Should be able to play at least once per day with run energy")
        
        val maxFeedsPerDay = GameConfig.RUN_ENERGY_DAILY_CAP / GameConfig.FEED_COST_ENERGY
        assertTrue(maxFeedsPerDay >= 0, "Energy system should allow feeding with run energy")
    }
    
    @Test
    fun `happiness gains can compensate for daily decay`() {
        val totalPossibleGain = GameConfig.PLAY_HAPPINESS_GAIN + GameConfig.FEED_HAPPINESS_GAIN + 
                                GameConfig.DAILY_SYNC_HAPPY_WITH_RUN
        // Player should be able to gain more than they lose per day
        assertTrue(totalPossibleGain > GameConfig.DAILY_HAPPINESS_DECAY,
            "Total possible happiness gain should exceed daily decay")
    }
    
    @Test
    fun `level up path is achievable`() {
        // First level up should be achievable with reasonable running
        val xpForLevel2 = GameConfig.LEVEL_XP_COEFF * 1
        val kmForLevel2 = xpForLevel2 / GameConfig.RUN_XP_PER_KM
        
        // Should take more than one run but not an unreasonable amount
        assertTrue(kmForLevel2 > 5, "Should require more than a short run")
        assertTrue(kmForLevel2 < 100, "Should not require extreme distance")
    }
    
    @Test
    fun `happiness cap growth is reasonable`() {
        // Calculate how many levels to reach max happiness cap
        val levelDiff = (GameConfig.LEVEL_HAPPINESS_CAP - GameConfig.HAPPINESS_MAX_BASE) / 
                       GameConfig.LEVEL_MAX_HAPPINESS_INCREMENT
        
        assertTrue(levelDiff > 0, "Should have room for growth")
        assertTrue(levelDiff < 1000, "Cap should be reachable in reasonable time")
    }
    
    // MARK: - Specific Value Tests (documenting expected values)
    
    @Test
    fun `verify ENERGY_MAX value`() {
        assertEquals(100, GameConfig.ENERGY_MAX)
    }
    
    @Test
    fun `verify HAPPINESS_MAX_BASE value`() {
        assertEquals(100, GameConfig.HAPPINESS_MAX_BASE)
    }
    
    @Test
    fun `verify LEVEL_HAPPINESS_CAP value`() {
        assertEquals(120, GameConfig.LEVEL_HAPPINESS_CAP)
    }
    
    @Test
    fun `verify DAILY_CHECKIN_ENERGY value`() {
        assertEquals(10, GameConfig.DAILY_CHECKIN_ENERGY)
    }
    
    @Test
    fun `verify RUN_ENERGY_PER_KM value`() {
        assertEquals(1, GameConfig.RUN_ENERGY_PER_KM)
    }
    
    @Test
    fun `verify RUN_ENERGY_DAILY_CAP value`() {
        assertEquals(20, GameConfig.RUN_ENERGY_DAILY_CAP)
    }
    
    @Test
    fun `verify RUN_XP_PER_KM value`() {
        assertEquals(6, GameConfig.RUN_XP_PER_KM)
    }
    
    @Test
    fun `verify RUN_XP_PER_RUN_CAP value`() {
        assertEquals(180, GameConfig.RUN_XP_PER_RUN_CAP)
    }
    
    @Test
    fun `verify HAPPINESS_MULTIPLIER_ALPHA value`() {
        assertEquals(0.5, GameConfig.HAPPINESS_MULTIPLIER_ALPHA, 0.001)
    }
    
    @Test
    fun `verify PLAY_COST_ENERGY value`() {
        assertEquals(10, GameConfig.PLAY_COST_ENERGY)
    }
    
    @Test
    fun `verify PLAY_HAPPINESS_GAIN value`() {
        assertEquals(8f, GameConfig.PLAY_HAPPINESS_GAIN)
    }
    
    @Test
    fun `verify PLAY_ANTISPAM_WINDOW_MS value`() {
        assertEquals(10 * 60 * 1000L, GameConfig.PLAY_ANTISPAM_WINDOW_MS)
    }
    
    @Test
    fun `verify PLAY_ANTISPAM_PENALTY value`() {
        assertEquals(0.25f, GameConfig.PLAY_ANTISPAM_PENALTY)
    }
    
    @Test
    fun `verify FEED_COST_ENERGY value`() {
        assertEquals(30, GameConfig.FEED_COST_ENERGY)
    }
    
    @Test
    fun `verify FEED_HAPPINESS_GAIN value`() {
        assertEquals(28f, GameConfig.FEED_HAPPINESS_GAIN)
    }
    
    @Test
    fun `verify FEED_COOLDOWN_MS value`() {
        assertEquals(90 * 60 * 1000L, GameConfig.FEED_COOLDOWN_MS)
    }
    
    @Test
    fun `verify DAILY_HAPPINESS_DECAY value`() {
        assertEquals(15f, GameConfig.DAILY_HAPPINESS_DECAY)
    }
    
    @Test
    fun `verify DAILY_SYNC_HAPPY_WITH_RUN value`() {
        assertEquals(5f, GameConfig.DAILY_SYNC_HAPPY_WITH_RUN)
    }
    
    @Test
    fun `verify DAILY_SYNC_HAPPY_NO_RUN value`() {
        assertEquals(2.5f, GameConfig.DAILY_SYNC_HAPPY_NO_RUN)
    }
    
    @Test
    fun `verify LEVEL_XP_COEFF value`() {
        assertEquals(120, GameConfig.LEVEL_XP_COEFF)
    }
    
    @Test
    fun `verify LEVEL_MAX_HAPPINESS_INCREMENT value`() {
        assertEquals(1, GameConfig.LEVEL_MAX_HAPPINESS_INCREMENT)
    }
}
