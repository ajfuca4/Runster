package ca.runster.ui.viewmodels

import ca.runster.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.runster.domain.AvatarMood
import ca.runster.domain.ActivitySource
import ca.runster.domain.RunActivity
import ca.runster.ui.Views.MainAppScreen
import ca.runster.ui.Views.MonsterScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.max
import androidx.compose.runtime.mutableStateOf
import android.content.Context
import android.util.Log
import ca.runster.StravaApi
import ca.runster.data.UserAuthService
import ca.runster.data.repositories.ActivityRepository
import ca.runster.data.dao.ActivityDao
import ca.runster.data.repositories.ChallengeRepository
import ca.runster.data.dao.ChallengeDao
import ca.runster.data.repositories.AvatarRepository
import ca.runster.data.dao.AvatarDao
import ca.runster.data.repositories.RunnerRepository
import ca.runster.data.dao.RunnerDao
import ca.runster.domain.AvatarModel
import ca.runster.domain.Avatar
import ca.runster.domain.ChallengeType
import ca.runster.domain.ChallengeStatus
import ca.runster.domain.AchievementService
import ca.runster.domain.AchievementProgress
import ca.runster.domain.Achievement
import ca.runster.domain.GameState
import ca.runster.data.GroqService
import ca.runster.domain.ActivityModel
import kotlinx.datetime.*
import java.util.UUID

// state holder for achievements ui
data class AchievementsState(
    val achievements: List<AchievementProgress> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = false,
    val newlyUnlocked: List<Achievement> = emptyList()
)

//game balance values, tweak these to adjust difficulty
object GameConfig {
    const val ENERGY_MAX = 100
    const val HAPPINESS_MAX = 100
    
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
}

//holds all the monster's current stats and state
data class MonsterState(
    val avatarNum: Int = 3,
    val level: Int = 1,
    val xp: Int = 0,
    val happiness: Float = 50f,
    val energy: Int = 50,
    val isStravaConnected: Boolean = false,
    val kmToday: Float = 0f,
    val runEnergyGrantedToday: Int = 0,
    val didCheckInToday: Boolean = false,
    val lastCheckInDate: String = "",
    val lastFeedTime: Long = 0L,
    val playHistory: List<Long> = emptyList(),
    val canPlay: Boolean = true,
    val canFeed: Boolean = true,
    val feedCooldownRemaining: Long = 0L,
    val lastStravaSyncDate: String = "",
    val lastSyncedStravaActivity: Instant? = null,
    val stravaHistoryInitialized: Boolean = false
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

// main viewmodel that handles monster state, activities, and game logic
class HomeViewModel(
    private val userId: String? = null
) : ViewModel() {

    private val activityRepository = ActivityRepository(ActivityDao())
    private val challengeRepository = ChallengeRepository(ChallengeDao())
    private val avatarRepository = AvatarRepository(AvatarDao(), AvatarModel())
    private val runnerRepository = RunnerRepository(RunnerDao())
    private val achievementService = AchievementService()
    private val groqService = GroqService()
    private val activityModel = ActivityModel()

    private val _achievementsState = MutableStateFlow(AchievementsState())
    val achievementsState: StateFlow<AchievementsState> = _achievementsState.asStateFlow()
    
    private val _runsterMessage = MutableStateFlow<String?>(null)
    val runsterMessage: StateFlow<String?> = _runsterMessage.asStateFlow()
    
    private val _weeklyGoal = MutableStateFlow(10.0)
    val weeklyGoal: StateFlow<Double> = _weeklyGoal.asStateFlow()

    var showAchievementsDialog = mutableStateOf(false)
    
    private val _activities = mutableStateOf<List<StravaApi.StravaActivity>>(emptyList())
    val activities: List<StravaApi.StravaActivity> get() = _activities.value
    
    private val _databaseActivities = MutableStateFlow<List<RunActivity>>(emptyList())
    val databaseActivities: StateFlow<List<RunActivity>> = _databaseActivities.asStateFlow()

    fun setActivities(list: List<StravaApi.StravaActivity>) {
        _activities.value = list
    }
    
    fun loadDatabaseActivities(userId: String) {
        viewModelScope.launch {
            try {
                val activities = activityRepository.getAllActivitiesByUser(userId)
                _databaseActivities.value = activities
                
                // Refresh message when activities change
                refreshRunsterMessage(userId)
            } catch (e: Exception) {
            }
        }
    }
    
    fun refreshDatabaseActivities(userId: String) {
        loadDatabaseActivities(userId)
    }
    
    // saves a manually entered run to the database
    fun addManualRun(
        distanceKm: Double,
        movingTimeMin: Int,
        startTime: Instant,
        userId: String
    ) {
        viewModelScope.launch {
            manualRunSaveError.value = null
            manualRunSaveSuccess.value = false
            
            try {
                if (userId.isBlank()) {
                    throw Exception("Invalid user ID: user ID is blank")
                }
                
                val activity = RunActivity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    source = ActivitySource.MANUAL,
                    startTimeUtc = startTime,
                    distanceKm = distanceKm,
                    movingTimeMin = movingTimeMin
                )
                
                activityRepository.addActivity(activity)
                
                val savedActivity = activityRepository.getActivityById(activity.id)
                if (savedActivity == null) {
                    throw Exception("Activity was not saved - verification query returned null")
                }
                
                refreshDatabaseActivities(userId)
                
                _activityRefreshTrigger.value = System.currentTimeMillis()
                
                syncRun(distanceKm.toFloat())
                
                updateChallengeProgress(userId)
                
                checkAndUnlockAchievements(userId)
                
                // Message will be refreshed by syncRun and loadDatabaseActivities
                
                manualRunSaveSuccess.value = true
                
                kotlinx.coroutines.delay(3000)
                manualRunSaveSuccess.value = false
                
            } catch (e: Exception) {
                val errorMsg = "Failed to save run: ${e.message}"
                manualRunSaveError.value = errorMsg
                
                kotlinx.coroutines.delay(5000)
                manualRunSaveError.value = null
            }
        }
    }

    private var _toHome = MutableStateFlow(false)
    private val _monsterState = MutableStateFlow(MonsterState())
    val monsterState: StateFlow<MonsterState> = _monsterState.asStateFlow()
    private var isInitialized = false
    private var currentUserId: String? = userId
    
    init {
        if (userId != null) {
            loadAvatarFromDatabase()
        }
        checkDailyReset()
        updateCooldowns()
    }
    
    fun loadAvatarFromDatabase(userIdParam: String? = null, isStravaConnected: Boolean? = null) {
        val targetUserId = userIdParam ?: userId
        if (targetUserId == null) return
        
        currentUserId = targetUserId
        
        viewModelScope.launch {
            try {
                val currentState = _monsterState.value
                val stravaFlag = isStravaConnected ?: currentState.isStravaConnected
                
                val avatar = avatarRepository.getAvatar(targetUserId)
                _monsterState.value = MonsterState(
                    avatarNum = avatar.avatarNumber,
                    level = avatar.level,
                    xp = avatar.xp,
                    happiness = avatar.happiness.coerceAtMost(GameConfig.HAPPINESS_MAX.toFloat()),
                    energy = avatar.energy.coerceIn(0, GameConfig.ENERGY_MAX),
                    isStravaConnected = stravaFlag,
                    lastStravaSyncDate = currentState.lastStravaSyncDate,
                    lastSyncedStravaActivity = currentState.lastSyncedStravaActivity,
                    stravaHistoryInitialized = currentState.stravaHistoryInitialized
                )
                
                val runner = runnerRepository.getRunner(targetUserId)
                _weeklyGoal.value = runner?.weeklyGoalKm ?: 10.0
                
                isInitialized = true
                
                if (targetUserId != null) {
                    refreshRunsterMessage(targetUserId)
                }
            } catch (e: Exception) {
                isInitialized = true
            }
        }
    }
    
    private fun saveAvatarToDatabase() {
        if (currentUserId == null || !isInitialized) return
        
        viewModelScope.launch {
            try {
                val state = _monsterState.value
                val currentAvatar = avatarRepository.getAvatar(currentUserId!!)
                
                val updatedAvatar = currentAvatar.copy(
                    level = state.level,
                    xp = state.xp,
                    happiness = state.happiness,
                    mood = state.mood,
                    avatarNumber = state.avatarNum,
                    energy = state.energy.coerceIn(0, GameConfig.ENERGY_MAX),
                    lastUpdated = Clock.System.now()
                )
                
                avatarRepository.saveAvatar(updatedAvatar)
            } catch (e: Exception) {
                // Silently fail - avatar will be saved on next update
            }
        }
    }
    
    suspend fun saveAndClearState() {
        val userId = currentUserId
        if (userId != null && isInitialized) {
            try {
                val state = _monsterState.value
                val currentAvatar = avatarRepository.getAvatar(userId)
                
                val updatedAvatar = currentAvatar.copy(
                    level = state.level,
                    xp = state.xp,
                    happiness = state.happiness,
                    mood = state.mood,
                    avatarNumber = state.avatarNum,
                    energy = state.energy.coerceIn(0, GameConfig.ENERGY_MAX),
                    lastUpdated = Clock.System.now()
                )
                
                avatarRepository.saveAvatar(updatedAvatar)
            } catch (e: Exception) {
            }
        }
        
        clearState()
    }
    
    fun clearState() {
        _monsterState.value = MonsterState()
        _databaseActivities.value = emptyList()
        _activities.value = emptyList()
        _weeklyGoal.value = 10.0
        _runsterMessage.value = null
        _achievementsState.value = AchievementsState()
        _selectedPage.value = 1
        currentUserId = null
        isInitialized = false
    }
    
//checks if we've crossed midnight since last checkin
    private fun checkDailyReset() {
        viewModelScope.launch {
            val today = getCurrentDate()
            if (_monsterState.value.lastCheckInDate != today) {
                performMidnightTick()
            }
        }
    }

    private val _selectedPage = MutableStateFlow(1)
    val selectedPage: StateFlow<Int> = _selectedPage
    
    private val _activityRefreshTrigger = MutableStateFlow(0L)
    val activityRefreshTrigger: StateFlow<Long> = _activityRefreshTrigger
    
    var showManualEntryDialog = mutableStateOf(false)
    var manualRunSaveError = mutableStateOf<String?>(null)
    var manualRunSaveSuccess = mutableStateOf(false)

    fun onStravaAuthCodeReceived(code: String) {
        _selectedPage.value = 1
        _monsterState.value = _monsterState.value.copy(
            isStravaConnected = true
        )
    }

    // resets daily counters and applies happiness decay at midnight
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
                
                val newHappiness = min(GameConfig.HAPPINESS_MAX.toFloat(), state.happiness + moodBonus)
                
                _monsterState.update {
                    it.copy(
                        energy = newEnergy,
                        happiness = newHappiness,
                        didCheckInToday = true,
                        lastCheckInDate = today
                    )
                }
                
                saveAvatarToDatabase() //persist happniess changes 
            }
        }
    }
    
    //updates monster stats when a run is completed
    fun syncRun(km: Float) {
        viewModelScope.launch {
            applyRunRewards(km)
        }
    }

    private fun applyRunRewards(km: Float) {
        val state = _monsterState.value
        val newKmToday = state.kmToday + km
        
        val energyFromKm = (km * GameConfig.RUN_ENERGY_PER_KM).toInt()
        val remainingEnergyCap = GameConfig.RUN_ENERGY_DAILY_CAP - state.runEnergyGrantedToday
        val grant = min(energyFromKm, remainingEnergyCap)
        val newEnergy = min(GameConfig.ENERGY_MAX, state.energy + grant)
        val newRunEnergyGranted = state.runEnergyGrantedToday + grant
        
        val baseXp = min((GameConfig.RUN_XP_PER_KM * km).toInt(), GameConfig.RUN_XP_PER_RUN_CAP)
        val happinessMultiplier = 1 + GameConfig.HAPPINESS_MULTIPLIER_ALPHA * (state.happiness / GameConfig.HAPPINESS_MAX)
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
        saveAvatarToDatabase() //persist XP and level changes to database
        
        if (!state.didCheckInToday) {
            performDailyCheckIn()
        }
        
        // Refresh message after run
        if (currentUserId != null) {
            refreshRunsterMessage(currentUserId!!)
        }
    }

    private fun grantXp(amount: Int) {
        if (amount <= 0) return
        _monsterState.update { state ->
            state.copy(xp = state.xp + amount)
        }
        checkLevelUp()
        saveAvatarToDatabase()
        currentUserId?.let { refreshRunsterMessage(it) }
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
            
            //save after level up completes
            if (state.level > 1) {
                saveAvatarToDatabase()
                
                // Refresh message after level up
                if (currentUserId != null) {
                    refreshRunsterMessage(currentUserId!!)
                }
            }
        }
    }
    
    // play action costs energy but gives happiness, has anti-spam built in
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
            val newHappiness = min(GameConfig.HAPPINESS_MAX.toFloat(), state.happiness + happinessGain)
            
            _monsterState.update {
                it.copy(
                    energy = it.energy - GameConfig.PLAY_COST_ENERGY,
                    happiness = newHappiness,
                    playHistory = (recentPlays + now).takeLast(3)
                )
            }
            
            updateCooldowns()
            saveAvatarToDatabase() //persist changes to database
            
            if (currentUserId != null) {
                refreshRunsterMessage(currentUserId!!)
            }
        }
    }
    
//feed action - costs lots of energy but big happiness boost
    fun feedMonster() {
        viewModelScope.launch {
            val state = _monsterState.value
            val now = System.currentTimeMillis()
            
            if (state.energy < GameConfig.FEED_COST_ENERGY) return@launch
            if (now - state.lastFeedTime < GameConfig.FEED_COOLDOWN_MS) return@launch
            
            val newHappiness = min(GameConfig.HAPPINESS_MAX.toFloat(), state.happiness + GameConfig.FEED_HAPPINESS_GAIN)
            
            _monsterState.update {
                it.copy(
                    energy = it.energy - GameConfig.FEED_COST_ENERGY,
                    happiness = newHappiness,
                    lastFeedTime = now
                )
            }
            
            updateCooldowns()
            saveAvatarToDatabase()
            
            if (currentUserId != null) {
                refreshRunsterMessage(currentUserId!!)
            }
        }
    }
    
    //recalculates whether feed and play buttons should be enabled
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
    
    fun syncActivities(context: Context? = null) {
        viewModelScope.launch {
            val userId = currentUserId ?: return@launch
            val state = _monsterState.value
            
            if (!state.isStravaConnected) {
                applyRunRewards(5f)
                return@launch
            }

            var remoteActivities: List<StravaApi.StravaActivity>? = null
            if (context != null) {
                var accessToken = UserAuthService.getStravaAccessToken(context)
                val refreshToken = UserAuthService.getStravaRefreshToken(context)
                val expiresAt = UserAuthService.getStravaTokenExpiresAt(context)

                if (!accessToken.isNullOrBlank() && expiresAt > 0 &&
                    Clock.System.now().epochSeconds >= expiresAt && !refreshToken.isNullOrBlank()
                ) {
                    try {
                        val refreshed = StravaApi.refreshAccessToken(refreshToken)
                        UserAuthService.setStravaTokens(
                            context,
                            refreshed.accessToken,
                            refreshed.refreshToken,
                            refreshed.expiresAt
                        )
                        accessToken = refreshed.accessToken
                    } catch (e: Exception) {
                        Log.e("HomeViewModel", "Failed to refresh Strava token", e)
                    }
                }

                if (!accessToken.isNullOrBlank()) {
                    try {
                        remoteActivities = StravaApi.getActivities(accessToken)
                        setActivities(remoteActivities!!)
                    } catch (e: Exception) {
                        Log.e("HomeViewModel", "Failed to fetch Strava activities", e)
                    }
                } else {
                    Log.w("HomeViewModel", "No Strava access token available for sync")
                }
            }
            
            val activities = try {
                activityRepository.getAllActivitiesByUser(userId)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Failed to load database activities", e)
                return@launch
            }
            
            _databaseActivities.value = activities
            _activityRefreshTrigger.value = System.currentTimeMillis()
            refreshRunsterMessage(userId)
            
            val today = getCurrentDate()
            var lastSyncDate = state.lastStravaSyncDate
            var lastSyncedInstant = state.lastSyncedStravaActivity
            var historyInitialized = state.stravaHistoryInitialized
            
            if (lastSyncDate != today) {
                grantXp(10)
                lastSyncDate = today
            }
            
            val stravaRuns = activities
                .filter { it.userId == userId && it.source == ActivitySource.STRAVA }
                .sortedBy { it.startTimeUtc }
            
            val newRuns = when {
                !historyInitialized -> emptyList()
                lastSyncedInstant == null -> stravaRuns
                else -> stravaRuns.filter { it.startTimeUtc > lastSyncedInstant }
            }
            
            if (!historyInitialized) {
                lastSyncedInstant = stravaRuns.maxOfOrNull { it.startTimeUtc } ?: Clock.System.now()
                historyInitialized = true
            } else if (newRuns.isNotEmpty()) {
                newRuns.forEach { applyRunRewards(it.distanceKm.toFloat()) }
                lastSyncedInstant = stravaRuns.maxOfOrNull { it.startTimeUtc } ?: lastSyncedInstant
                updateChallengeProgress(userId)
                checkAndUnlockAchievements(userId)
            }
            
            _monsterState.update {
                it.copy(
                    lastStravaSyncDate = lastSyncDate,
                    lastSyncedStravaActivity = lastSyncedInstant,
                    stravaHistoryInitialized = historyInitialized
                )
            }
        }
    }
    
    private fun getCurrentDate(): String {
        return kotlinx.datetime.Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.UTC).date.toString()
    }
    
    //recalculates challenge progress based on activities within the challenge timeframe
    private fun updateChallengeProgress(userId: String) {
        viewModelScope.launch {
            try {
                val activeChallenges = challengeRepository.getActiveChallenges(userId)
                
                val allActivities = activityRepository.getAllActivitiesByUser(userId)
                
                for (challenge in activeChallenges) {
                    if (challenge.status != ChallengeStatus.ACTIVE) {
                        continue
                    }
                    
                    val startDate = challenge.startDate
                    val endDate = challenge.endDate
                    
                    if (startDate == null || endDate == null) {
                        continue
                    }
                    
                    val challengeActivities = allActivities.filter { activity ->
                        activity.startTimeUtc >= startDate && activity.startTimeUtc <= endDate
                    }
                    
                    val progress = when (challenge.challengeType) {
                        ChallengeType.DISTANCE -> {
                            challengeActivities.sumOf { it.distanceKm }
                        }
                        ChallengeType.DURATION -> {
                            challengeActivities.sumOf { it.movingTimeMin.toDouble() }
                        }
                        ChallengeType.RUNS_COUNT -> {
                            challengeActivities.size.toDouble()
                        }
                        ChallengeType.STREAK -> {
                            val runDates: List<LocalDate> = challengeActivities
                                .map { it.startTimeUtc.toLocalDateTime(TimeZone.UTC).date }
                                .toSet()
                                .sorted()
                            
                            if (runDates.isEmpty()) {
                                0.0
                            } else {
                                var maxStreak = 1
                                var currentStreak = 1
                                
                                for (i in 1 until runDates.size) {
                                    val prevDate: LocalDate = runDates[i - 1]
                                    val currDate: LocalDate = runDates[i]
                                    val expectedNextDate = prevDate.plus(DatePeriod(days = 1))
                                    if (currDate == expectedNextDate) {
                                        currentStreak++
                                        maxStreak = maxOf(maxStreak, currentStreak)
                                    } else {
                                        currentStreak = 1
                                    }
                                }
                                
                                maxStreak.toDouble()
                            }
                        }
                    }

                    if (challenge.challengerId == userId) {
                        challengeRepository.updateChallengerProgress(challenge.id, progress)
                    } else if (challenge.challengedId == userId) {
                        challengeRepository.updateChallengedProgress(challenge.id, progress)
                    }
                }
                
                refreshRunsterMessage(userId)
            } catch (e: Exception) {
            }
        }
    }

// fetches achievement progress from repository
    fun loadAchievements(userId: String) {
        viewModelScope.launch {
            _achievementsState.update { it.copy(isLoading = true) }
            try {
                val achievements = achievementService.getAchievementProgress(userId)
                val unlockedCount = achievementService.getUnlockedCount(userId)
                val totalCount = achievementService.getTotalCount()
                
                _achievementsState.update {
                    it.copy(
                        achievements = achievements,
                        unlockedCount = unlockedCount,
                        totalCount = totalCount,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _achievementsState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun checkAndUnlockAchievements(userId: String) {
        viewModelScope.launch {
            try {
                val newlyUnlocked = achievementService.checkAndUnlockAchievements(userId)
                if (newlyUnlocked.isNotEmpty()) {
                    _achievementsState.update {
                        it.copy(newlyUnlocked = newlyUnlocked)
                    }
                    loadAchievements(userId)
                    
                    // Refresh message when achievements change
                    refreshRunsterMessage(userId)
                }
            } catch (e: Exception) {
            }
        }
    }

    fun clearNewlyUnlockedAchievements() {
        _achievementsState.update { it.copy(newlyUnlocked = emptyList()) }
    }

    fun openAchievementsDialog() {
        showAchievementsDialog.value = true
    }

    fun closeAchievementsDialog() {
        showAchievementsDialog.value = false
    }
    
    private fun refreshRunsterMessage(userId: String) {
        val weeklyGoalKm = _weeklyGoal.value
        generateRunsterMessage(userId, weeklyGoalKm)
    }
    
    // calls the groq api to generate a personalized message from the monster
    fun generateRunsterMessage(userId: String, weeklyGoalKm: Double) {
        viewModelScope.launch {
            try {
                val monsterState = _monsterState.value
                val activities = _databaseActivities.value
                val achievements = _achievementsState.value
                
                val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
                val dayOfWeek = today.dayOfWeek.value
                val weekStart = today.minus(DatePeriod(days = dayOfWeek - 1))
                val completedKm = activityModel.totalKmInWeek(activities, userId, weekStart)
                val runsThisWeek = activityModel.forUserInWeek(activities, userId, weekStart).size
                
                val kmToday = activities
                    .filter { it.userId == userId }
                    .filter { 
                        val activityDate = it.startTimeUtc.toLocalDateTime(TimeZone.UTC).date
                        activityDate == today
                    }
                    .sumOf { it.distanceKm }
                    .toFloat()
                
                val activeChallenges = challengeRepository.getActiveChallenges(userId)
                
                val runner = runnerRepository.getRunner(userId)
                val displayName = runner?.displayName ?: "Runner"
                
                val gameState = GameState(
                    level = monsterState.level,
                    xp = monsterState.xp,
                    xpToNextLevel = monsterState.xpToNextLevel,
                    happiness = monsterState.happiness,
                    maxHappiness = GameConfig.HAPPINESS_MAX,
                    energy = monsterState.energy,
                    mood = monsterState.mood,
                    weeklyProgressKm = completedKm,
                    weeklyGoalKm = weeklyGoalKm,
                    runsThisWeek = runsThisWeek,
                    kmToday = kmToday,
                    activeChallengesCount = activeChallenges.size,
                    achievementsUnlocked = achievements.unlockedCount,
                    totalAchievements = achievements.totalCount,
                    displayName = displayName
                )
                
                val message = groqService.generateRunsterMessage(gameState)
                _runsterMessage.value = message ?: getFallbackMessage(gameState)
            } catch (e: Exception) {
                val runner = runnerRepository.getRunner(userId)
                val displayName = runner?.displayName ?: "Runner"
                
                _runsterMessage.value = getFallbackMessage(
                    GameState(
                        level = _monsterState.value.level,
                        xp = _monsterState.value.xp,
                        xpToNextLevel = _monsterState.value.xpToNextLevel,
                        happiness = _monsterState.value.happiness,
                        maxHappiness = GameConfig.HAPPINESS_MAX,
                        energy = _monsterState.value.energy,
                        mood = _monsterState.value.mood,
                        weeklyProgressKm = 0.0,
                        weeklyGoalKm = weeklyGoalKm,
                        runsThisWeek = 0,
                        kmToday = _monsterState.value.kmToday,
                        activeChallengesCount = 0,
                        achievementsUnlocked = _achievementsState.value.unlockedCount,
                        totalAchievements = _achievementsState.value.totalCount,
                        displayName = displayName
                    )
                )
            }
        }
    }
    
//fallback messages when groq api is unavailable
    private fun getFallbackMessage(gameState: GameState): String {
        val name = gameState.displayName
        return when {
            gameState.runsThisWeek == 0 && gameState.kmToday == 0f -> 
                "Ready to start your running journey, $name? I believe in you! Let's get moving together."
            gameState.weeklyProgressPercentage < 0.3 -> 
                "Every step counts, $name! You're building great habits. Keep going, you've got this!"
            gameState.happiness < 30 -> 
                "I'm here for you, $name! Let's go for a run together and boost our energy."
            gameState.isWeeklyGoalAchieved -> 
                "Amazing work, $name! You crushed your weekly goal. I'm so proud of you!"
            else -> 
                "You're doing great, $name! Keep up the fantastic work!"
        }
    }
}

//maps avatar number and mood to the correct drawable resource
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

