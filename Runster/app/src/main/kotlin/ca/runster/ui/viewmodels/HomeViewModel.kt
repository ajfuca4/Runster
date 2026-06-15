package ca.runster.ui.viewmodels

import ca.runster.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.runster.domain.AvatarMood
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.max

object GameConfig {
    const val ENERGY_MAX = 100
    const val HAPPINESS_MAX_BASE = 100
    const val LEVEL_HAPPINESS_CAP = 120
    
    const val DAILY_CHECKIN_ENERGY = 10
    const val RUN_ENERGY_PER_KM = 1
    const val RUN_ENERGY_DAILY_CAP = 20
    
    const val RUN_XP_PER_KM = 6
    const val RUN_XP_PER_RUN_CAP = 180
    const val HAPPINESS_MULTIPLIER_ALPHA = 0.5
    
    const val PLAY_COST_ENERGY = 10
    const val PLAY_HAPPINESS_GAIN = 8f
    const val PLAY_ANTISPAM_WINDOW_MS = 10 * 60 * 1000L
    const val PLAY_ANTISPAM_PENALTY = 0.25f
    
    const val FEED_COST_ENERGY = 30
    const val FEED_HAPPINESS_GAIN = 28f
    const val FEED_COOLDOWN_MS = 90 * 60 * 1000L
    
    const val DAILY_HAPPINESS_DECAY = 15f
    const val DAILY_SYNC_HAPPY_WITH_RUN = 5f
    const val DAILY_SYNC_HAPPY_NO_RUN = 2.5f
    
    const val LEVEL_XP_COEFF = 120
    const val LEVEL_MAX_HAPPINESS_INCREMENT = 1
}

data class MonsterState(
    val avatarNum: Int = 3,
    val level: Int = 1,
    val xp: Int = 0,
    val happiness: Float = 50f,
    val energy: Int = 50,
    val maxHappiness: Int = GameConfig.HAPPINESS_MAX_BASE,
    val isStravaConnected: Boolean = false,
    val kmToday: Float = 0f,
    val runEnergyGrantedToday: Int = 0,
    val didCheckInToday: Boolean = false,
    val lastCheckInDate: String = "",
    val lastFeedTime: Long = 0L,
    val playHistory: List<Long> = emptyList(),
    val canPlay: Boolean = true,
    val canFeed: Boolean = true,
    val feedCooldownRemaining: Long = 0L
) {
    val mood: AvatarMood
        get() = when (happiness.toInt()) {
            in 70..100 -> AvatarMood.HAPPY
            in 40..69 -> AvatarMood.NEUTRAL
            else -> AvatarMood.TIRED
        }
    
    val xpToNextLevel: Int
        get() = GameConfig.LEVEL_XP_COEFF * level
    
    val xpProgress: Float
        get() = xp.toFloat() / xpToNextLevel.toFloat()
}

class HomeViewModel : ViewModel() {
    private val _monsterState = MutableStateFlow(MonsterState())
    val monsterState: StateFlow<MonsterState> = _monsterState.asStateFlow()
    
    init {
        checkDailyReset()
        updateCooldowns()
    }
    
    private fun checkDailyReset() {
        viewModelScope.launch {
            val today = getCurrentDate()
            if (_monsterState.value.lastCheckInDate != today) {
                performMidnightTick()
            }
        }
    }
    
    private fun performMidnightTick() {
        _monsterState.update { state ->
            state.copy(
                happiness = max(0f, state.happiness - GameConfig.DAILY_HAPPINESS_DECAY),
                kmToday = 0f,
                runEnergyGrantedToday = 0,
                didCheckInToday = false,
                lastCheckInDate = ""
            )
        }
    }
    
    fun performDailyCheckIn() {
        viewModelScope.launch {
            val state = _monsterState.value
            if (!state.didCheckInToday) {
                val today = getCurrentDate()
                var newEnergy = min(GameConfig.ENERGY_MAX, state.energy + GameConfig.DAILY_CHECKIN_ENERGY)
                
                val moodBonus = if (state.kmToday >= 1f) {
                    GameConfig.DAILY_SYNC_HAPPY_WITH_RUN
                } else {
                    GameConfig.DAILY_SYNC_HAPPY_NO_RUN
                }
                
                val newHappiness = min(state.maxHappiness.toFloat(), state.happiness + moodBonus)
                
                _monsterState.update {
                    it.copy(
                        energy = newEnergy,
                        happiness = newHappiness,
                        didCheckInToday = true,
                        lastCheckInDate = today
                    )
                }
            }
        }
    }
    
    fun syncRun(km: Float) {
        viewModelScope.launch {
            val state = _monsterState.value
            val newKmToday = state.kmToday + km
            
            val energyFromKm = (km * GameConfig.RUN_ENERGY_PER_KM).toInt()
            val remainingEnergyCap = GameConfig.RUN_ENERGY_DAILY_CAP - state.runEnergyGrantedToday
            val grant = min(energyFromKm, remainingEnergyCap)
            val newEnergy = min(GameConfig.ENERGY_MAX, state.energy + grant)
            val newRunEnergyGranted = state.runEnergyGrantedToday + grant
            
            val baseXp = min((GameConfig.RUN_XP_PER_KM * km).toInt(), GameConfig.RUN_XP_PER_RUN_CAP)
            val happinessMultiplier = 1 + GameConfig.HAPPINESS_MULTIPLIER_ALPHA * (state.happiness / state.maxHappiness)
            val xpGain = floor(baseXp * happinessMultiplier).toInt()
            
            _monsterState.update {
                it.copy(
                    kmToday = newKmToday,
                    energy = newEnergy.coerceAtMost(GameConfig.ENERGY_MAX),
                    runEnergyGrantedToday = newRunEnergyGranted,
                    xp = it.xp + xpGain
                )
            }
            
            checkLevelUp()
            
            if (!state.didCheckInToday) {
                performDailyCheckIn()
            }
        }
    }
    
    private fun checkLevelUp() {
        viewModelScope.launch {
            var state = _monsterState.value
            
            while (state.xp >= state.xpToNextLevel) {
                val remainingXp = state.xp - state.xpToNextLevel
                val newLevel = state.level + 1
                
                _monsterState.update {
                    it.copy(
                        level = newLevel,
                        xp = remainingXp
                    )
                }
                
                state = _monsterState.value
            }
        }
    }
    
    fun playWithMonster() {
        viewModelScope.launch {
            val state = _monsterState.value
            
            if (state.energy < GameConfig.PLAY_COST_ENERGY) return@launch
            
            val now = System.currentTimeMillis()
            
            val recentPlays = state.playHistory.filter { now - it < GameConfig.PLAY_ANTISPAM_WINDOW_MS }
            val antispamFactor = if (recentPlays.size >= 1) {
                1f - GameConfig.PLAY_ANTISPAM_PENALTY
            } else {
                1f
            }
            
            val happinessGain = GameConfig.PLAY_HAPPINESS_GAIN * antispamFactor
            val newHappiness = min(state.maxHappiness.toFloat(), state.happiness + happinessGain)
            
            _monsterState.update {
                it.copy(
                    energy = it.energy - GameConfig.PLAY_COST_ENERGY,
                    happiness = newHappiness,
                    playHistory = (recentPlays + now).takeLast(3)
                )
            }
            
            updateCooldowns()
        }
    }
    
    fun feedMonster() {
        viewModelScope.launch {
            val state = _monsterState.value
            val now = System.currentTimeMillis()
            
            if (state.energy < GameConfig.FEED_COST_ENERGY) return@launch
            if (now - state.lastFeedTime < GameConfig.FEED_COOLDOWN_MS) return@launch
            
            val newHappiness = min(state.maxHappiness.toFloat(), state.happiness + GameConfig.FEED_HAPPINESS_GAIN)
            
            _monsterState.update {
                it.copy(
                    energy = it.energy - GameConfig.FEED_COST_ENERGY,
                    happiness = newHappiness,
                    lastFeedTime = now
                )
            }
            
            updateCooldowns()
        }
    }
    
    private fun updateCooldowns() {
        viewModelScope.launch {
            val state = _monsterState.value
            val now = System.currentTimeMillis()
            
            val feedCooldownRemaining = max(0L, GameConfig.FEED_COOLDOWN_MS - (now - state.lastFeedTime))
            val canFeed = state.energy >= GameConfig.FEED_COST_ENERGY && feedCooldownRemaining == 0L
            val canPlay = state.energy >= GameConfig.PLAY_COST_ENERGY
            
            _monsterState.update {
                it.copy(
                    canFeed = canFeed,
                    canPlay = canPlay,
                    feedCooldownRemaining = feedCooldownRemaining
                )
            }
        }
    }
    
    fun syncActivities() {
        viewModelScope.launch {
            syncRun(5f)
        }
    }
    
    private fun getCurrentDate(): String {
        return java.time.LocalDate.now().toString()
    }


}

fun monsterDrawable(number: Int, mood: AvatarMood): Int {
    return when (mood) {
        AvatarMood.HAPPY -> when (number) {
            1 -> R.drawable.runster_character_1_happy
            2 -> R.drawable.runster_character_2_happy
            else -> R.drawable.runster_character_3_happy
        }

        AvatarMood.NEUTRAL -> when (number) {
            1 -> R.drawable.runster_character_1_neutral
            2 -> R.drawable.runster_character_2_neutral
            else -> R.drawable.runster_character_3_neutral
        }

        else -> when (number) {
            1 -> R.drawable.runster_character_1_tired
            2 -> R.drawable.runster_character_2_tired
            else -> R.drawable.runster_character_3_tired
        }
    }
}
