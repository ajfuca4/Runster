package ca.runster.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.runster.data.dao.ChallengeDao
import ca.runster.data.repositories.ChallengeRepository
import ca.runster.domain.Challenge
import ca.runster.domain.ChallengeStatus
import ca.runster.domain.ChallengeType
import ca.runster.domain.ChallengeUI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime

//holds all challenge-related UI state
data class ChallengesState(
    val activeChallenges: List<ChallengeUI> = emptyList(),
    val completedChallenges: List<ChallengeUI> = emptyList(),
    val pendingReceived: List<ChallengeUI> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showCreateDialog: Boolean = false,
    val createDialogFriend: Friend? = null,
    val successMessage: String? = null
)

// manages challenge creation, acceptance, and progress tracking
class ChallengesViewModel : ViewModel() {
    
    private val repository = ChallengeRepository(ChallengeDao())
    
    private val _state = MutableStateFlow(ChallengesState())
    val state: StateFlow<ChallengesState> = _state.asStateFlow()
    
    private var currentUserId: String? = null
    
    fun loadChallenges(userId: String) {
        currentUserId = userId
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                val active = repository.getActiveChallenges(userId)
                val completed = repository.getCompletedChallenges(userId)
                val pendingReceived = repository.getPendingChallenges(userId)
                
                _state.value = _state.value.copy(
                    activeChallenges = active.map { toUI(it, userId) },
                    completedChallenges = completed.map { toUI(it, userId) },
                    pendingReceived = pendingReceived.map { toUI(it, userId) },
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to load challenges: ${e.message}"
                )
            }
        }
    }
    
    fun refreshChallenges() {
        currentUserId?.let { loadChallenges(it) }
    }
    
    fun showCreateChallengeDialog(friend: Friend) {
        _state.value = _state.value.copy(
            showCreateDialog = true,
            createDialogFriend = friend
        )
    }
    
    fun hideCreateChallengeDialog() {
        _state.value = _state.value.copy(
            showCreateDialog = false,
            createDialogFriend = null
        )
    }
    
    fun createChallenge(
        challengedId: String,
        challengeType: ChallengeType,
        targetValue: Double,
        durationDays: Int,
        challengerName: String,
        challengedName: String,
        challengerAvatar: Int,
        challengedAvatar: Int
    ) {
        val userId = currentUserId ?: return
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
            val result = repository.createChallenge(
                challengerId = userId,
                challengedId = challengedId,
                challengeType = challengeType,
                targetValue = targetValue,
                durationDays = durationDays,
                challengerName = challengerName,
                challengedName = challengedName,
                challengerAvatar = challengerAvatar,
                challengedAvatar = challengedAvatar
            )
            
            result.fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        showCreateDialog = false,
                        createDialogFriend = null,
                        successMessage = "Challenge sent to $challengedName!"
                    )
                    refreshChallenges()
                    
                    // Clear success message after delay
                    kotlinx.coroutines.delay(3000)
                    _state.value = _state.value.copy(successMessage = null)
                },
                onFailure = { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Failed to create challenge: ${e.message}"
                    )
                }
            )
        }
    }
    
// accept an incoming challenge and start the competition
    fun acceptChallenge(challengeId: String) {
        viewModelScope.launch {
            val result = repository.acceptChallenge(challengeId)
            result.fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        successMessage = "Challenge accepted! Let's go!"
                    )
                    refreshChallenges()
                    kotlinx.coroutines.delay(3000)
                    _state.value = _state.value.copy(successMessage = null)
                },
                onFailure = { e ->
                    _state.value = _state.value.copy(
                        error = "Failed to accept challenge: ${e.message}"
                    )
                }
            )
        }
    }
    
//decline challenge request from another user
    fun declineChallenge(challengeId: String) {
        viewModelScope.launch {
            val result = repository.declineChallenge(challengeId)
            result.fold(
                onSuccess = { refreshChallenges() },
                onFailure = { e ->
                    _state.value = _state.value.copy(
                        error = "Failed to decline challenge: ${e.message}"
                    )
                }
            )
        }
    }
    
    fun cancelChallenge(challengeId: String) {
        viewModelScope.launch {
            val result = repository.cancelChallenge(challengeId)
            result.fold(
                onSuccess = { refreshChallenges() },
                onFailure = { e ->
                    _state.value = _state.value.copy(
                        error = "Failed to cancel challenge: ${e.message}"
                    )
                }
            )
        }
    }
    
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
    
    // converts the domain challenge to a UI-friendly format
    private fun toUI(challenge: Challenge, userId: String): ChallengeUI {
        val isChallenger = challenge.challengerId == userId
        val opponentName = if (isChallenger) {
            challenge.challengedName ?: "Opponent"
        } else {
            challenge.challengerName ?: "Opponent"
        }
        val opponentAvatar = if (isChallenger) challenge.challengedAvatar else challenge.challengerAvatar
        
        val myProgress = if (isChallenger) challenge.challengerProgress else challenge.challengedProgress
        val opponentProgress = if (isChallenger) challenge.challengedProgress else challenge.challengerProgress
        
        val progressPercentage = (myProgress / challenge.targetValue).toFloat().coerceIn(0f, 1f)
        val opponentProgressPercentage = (opponentProgress / challenge.targetValue).toFloat().coerceIn(0f, 1f)
        
        val isWinning = myProgress > opponentProgress
        
        val daysRemaining = challenge.endDate?.let { endDate ->
            val now = Clock.System.now()
            val nowDate = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
            val endLocalDate = endDate.toLocalDateTime(TimeZone.currentSystemDefault()).date
            nowDate.daysUntil(endLocalDate).coerceAtLeast(0)
        }
        
        val statusText = when (challenge.status) {
            ChallengeStatus.PENDING -> if (isChallenger) "Waiting for response..." else "Pending your response"
            ChallengeStatus.ACTIVE -> when {
                daysRemaining == 0 -> "Final day!"
                daysRemaining == 1 -> "1 day left"
                daysRemaining != null -> "$daysRemaining days left"
                else -> "In progress"
            }
            ChallengeStatus.COMPLETED -> when {
                challenge.winnerId == userId -> "You won!"
                challenge.winnerId != null -> "You lost"
                else -> "Completed"
            }
            ChallengeStatus.DECLINED -> "Declined"
            ChallengeStatus.CANCELLED -> "Cancelled"
        }
        
        val canRespond = challenge.status == ChallengeStatus.PENDING && !isChallenger
        
        return ChallengeUI(
            challenge = challenge,
            isChallenger = isChallenger,
            opponentName = opponentName,
            opponentAvatar = opponentAvatar,
            myProgress = myProgress,
            opponentProgress = opponentProgress,
            progressPercentage = progressPercentage,
            opponentProgressPercentage = opponentProgressPercentage,
            isWinning = isWinning,
            daysRemaining = daysRemaining,
            statusText = statusText,
            canRespond = canRespond
        )
    }
}

