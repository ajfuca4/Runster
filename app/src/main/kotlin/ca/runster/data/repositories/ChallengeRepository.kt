package ca.runster.data.repositories

import ca.runster.data.dao.IChallengeDao
import ca.runster.domain.Challenge
import ca.runster.domain.ChallengeStatus
import ca.runster.domain.ChallengeType
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import java.util.UUID
import kotlin.time.Duration.Companion.days

// handles all challenge-related data operations
class ChallengeRepository(
    private val challengeDao: IChallengeDao
) : IChallengeRepository {
    
    override suspend fun createChallenge(
        challengerId: String,
        challengedId: String,
        challengeType: ChallengeType,
        targetValue: Double,
        durationDays: Int,
        challengerName: String?,
        challengedName: String?,
        challengerAvatar: Int,
        challengedAvatar: Int
    ): Result<Challenge> {
        val challenge = Challenge(
            id = UUID.randomUUID().toString(),
            challengerId = challengerId,
            challengedId = challengedId,
            challengeType = challengeType,
            targetValue = targetValue,
            challengerProgress = 0.0,
            challengedProgress = 0.0,
            status = ChallengeStatus.PENDING,
            winnerId = null,
            createdAt = Clock.System.now(),
            startDate = null,
            endDate = null,
            durationDays = durationDays,
            challengerName = challengerName,
            challengedName = challengedName,
            challengerAvatar = challengerAvatar,
            challengedAvatar = challengedAvatar
        )
        
        return challengeDao.create(challenge).map { challenge }
    }
    
    override suspend fun getChallengeById(id: String): Challenge? {
        return challengeDao.getById(id).getOrNull()
    }
    
//gets all challenges for a user, sorted newest first
    override suspend fun getAllChallengesForUser(userId: String): List<Challenge> {
        return challengeDao.getAllByUser(userId).getOrElse { emptyList() }
            .sortedByDescending { it.createdAt }
    }
    
    override suspend fun getActiveChallenges(userId: String): List<Challenge> {
        val active = challengeDao.getActiveByUser(userId).getOrElse { emptyList() }
        val pending = challengeDao.getPendingForUser(userId).getOrElse { emptyList() }
        
        // Also include pending challenges that the user sent
        val pendingSent = challengeDao.getAllByUser(userId).getOrElse { emptyList() }
            .filter { it.status == ChallengeStatus.PENDING && it.challengerId == userId }
        
        return (active + pending + pendingSent)
            .distinctBy { it.id }
            .sortedByDescending { it.createdAt }
    }
    
    override suspend fun getPendingChallenges(userId: String): List<Challenge> {
        return challengeDao.getPendingForUser(userId).getOrElse { emptyList() }
            .sortedByDescending { it.createdAt }
    }
    
    override suspend fun getCompletedChallenges(userId: String): List<Challenge> {
        return challengeDao.getCompletedByUser(userId).getOrElse { emptyList() }
            .sortedByDescending { it.createdAt }
    }
    
    //accepts challenge and sets start/end dates based on duration
    override suspend fun acceptChallenge(challengeId: String): Result<Unit> {
        val challenge = getChallengeById(challengeId)
            ?: return Result.failure(Exception("Challenge not found"))
        
        val now = Clock.System.now()
        val endDate = now.plus(challenge.durationDays.days)
        
        return challengeDao.acceptChallenge(challengeId, now, endDate)
    }
    
    override suspend fun declineChallenge(challengeId: String): Result<Unit> {
        return challengeDao.updateStatus(challengeId, ChallengeStatus.DECLINED)
    }
    
    override suspend fun cancelChallenge(challengeId: String): Result<Unit> {
        return challengeDao.updateStatus(challengeId, ChallengeStatus.CANCELLED)
    }
    
    override suspend fun updateChallengerProgress(challengeId: String, progress: Double): Result<Unit> {
        val result = challengeDao.updateProgress(challengeId, challengerProgress = progress, challengedProgress = null)
        if (result.isSuccess) {
            checkAndUpdateChallengeCompletion(challengeId)
        }
        return result
    }
    
    override suspend fun updateChallengedProgress(challengeId: String, progress: Double): Result<Unit> {
        val result = challengeDao.updateProgress(challengeId, challengerProgress = null, challengedProgress = progress)
        if (result.isSuccess) {
            checkAndUpdateChallengeCompletion(challengeId)
        }
        return result
    }
    
    override suspend fun completeChallenge(challengeId: String, winnerId: String): Result<Unit> {
        return challengeDao.setWinner(challengeId, winnerId)
    }
    
    //checks if challenge is done and determines the winner
    override suspend fun checkAndUpdateChallengeCompletion(challengeId: String): Result<Unit> {
        val challenge = getChallengeById(challengeId)
            ?: return Result.failure(Exception("Challenge not found"))
        
        if (challenge.status != ChallengeStatus.ACTIVE) {
            return Result.success(Unit)
        }
        
        // Check if either user has reached the target
        val challengerReachedTarget = challenge.challengerProgress >= challenge.targetValue
        val challengedReachedTarget = challenge.challengedProgress >= challenge.targetValue
        
        // Check if challenge has expired
        val now = Clock.System.now()
        val hasExpired = challenge.endDate?.let { now >= it } ?: false
        
        when {
            // Someone reached the target first
            challengerReachedTarget && !challengedReachedTarget -> {
                return completeChallenge(challengeId, challenge.challengerId)
            }
            challengedReachedTarget && !challengerReachedTarget -> {
                return completeChallenge(challengeId, challenge.challengedId)
            }
            // Both reached target - whoever has more wins
            challengerReachedTarget && challengedReachedTarget -> {
                val winnerId = if (challenge.challengerProgress >= challenge.challengedProgress) {
                    challenge.challengerId
                } else {
                    challenge.challengedId
                }
                return completeChallenge(challengeId, winnerId)
            }
            // Time expired - whoever has more progress wins
            hasExpired -> {
                val winnerId = if (challenge.challengerProgress >= challenge.challengedProgress) {
                    challenge.challengerId
                } else {
                    challenge.challengedId
                }
                return completeChallenge(challengeId, winnerId)
            }
        }
        
        return Result.success(Unit)
    }
}

