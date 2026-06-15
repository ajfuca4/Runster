package ca.runster.data.dao

import ca.runster.domain.Challenge
import ca.runster.domain.ChallengeStatus

interface IChallengeDao {
    suspend fun create(challenge: Challenge): Result<Unit>
    suspend fun getById(id: String): Result<Challenge?>
    suspend fun getAllByUser(userId: String): Result<List<Challenge>>
    suspend fun getActiveByUser(userId: String): Result<List<Challenge>>
    suspend fun getPendingForUser(userId: String): Result<List<Challenge>>
    suspend fun getCompletedByUser(userId: String): Result<List<Challenge>>
    suspend fun updateStatus(id: String, status: ChallengeStatus): Result<Unit>
    suspend fun updateProgress(id: String, challengerProgress: Double?, challengedProgress: Double?): Result<Unit>
    suspend fun setWinner(id: String, winnerId: String): Result<Unit>
    suspend fun delete(id: String): Result<Unit>
    suspend fun acceptChallenge(id: String, startDate: kotlinx.datetime.Instant, endDate: kotlinx.datetime.Instant): Result<Unit>
}

