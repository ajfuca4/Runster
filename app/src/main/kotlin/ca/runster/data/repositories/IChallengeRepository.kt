package ca.runster.data.repositories

import ca.runster.domain.Challenge
import ca.runster.domain.ChallengeStatus
import ca.runster.domain.ChallengeType
import kotlinx.datetime.Instant

interface IChallengeRepository {
    suspend fun createChallenge(
        challengerId: String,
        challengedId: String,
        challengeType: ChallengeType,
        targetValue: Double,
        durationDays: Int,
        challengerName: String?,
        challengedName: String?,
        challengerAvatar: Int,
        challengedAvatar: Int
    ): Result<Challenge>
    
    suspend fun getChallengeById(id: String): Challenge?
    suspend fun getAllChallengesForUser(userId: String): List<Challenge>
    suspend fun getActiveChallenges(userId: String): List<Challenge>
    suspend fun getPendingChallenges(userId: String): List<Challenge>
    suspend fun getCompletedChallenges(userId: String): List<Challenge>
    
    suspend fun acceptChallenge(challengeId: String): Result<Unit>
    suspend fun declineChallenge(challengeId: String): Result<Unit>
    suspend fun cancelChallenge(challengeId: String): Result<Unit>
    
    suspend fun updateChallengerProgress(challengeId: String, progress: Double): Result<Unit>
    suspend fun updateChallengedProgress(challengeId: String, progress: Double): Result<Unit>
    
    suspend fun completeChallenge(challengeId: String, winnerId: String): Result<Unit>
    suspend fun checkAndUpdateChallengeCompletion(challengeId: String): Result<Unit>
}

