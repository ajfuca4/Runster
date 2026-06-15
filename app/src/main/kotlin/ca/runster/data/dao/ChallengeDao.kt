package ca.runster.data.dao

import ca.runster.domain.Challenge
import ca.runster.domain.ChallengeStatus
import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class ChallengeDao : IChallengeDao {
    private val client = SupabaseClient.client

    override suspend fun create(challenge: Challenge): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["challenges"].insert(challenge)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to create challenge: ${e.message}", e))
        }
    }

    override suspend fun getById(id: String): Result<Challenge?> = withContext(Dispatchers.IO) {
        try {
            val challenge = client.postgrest["challenges"]
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingleOrNull<Challenge>()
            Result.success(challenge)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllByUser(userId: String): Result<List<Challenge>> = withContext(Dispatchers.IO) {
        try {
            val challenges = client.postgrest["challenges"]
                .select {
                    filter {
                        or {
                            eq("challenger_id", userId)
                            eq("challenged_id", userId)
                        }
                    }
                }
                .decodeList<Challenge>()
            Result.success(challenges)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getActiveByUser(userId: String): Result<List<Challenge>> = withContext(Dispatchers.IO) {
        try {
            val challenges = client.postgrest["challenges"]
                .select {
                    filter {
                        or {
                            eq("challenger_id", userId)
                            eq("challenged_id", userId)
                        }
                        eq("status", ChallengeStatus.ACTIVE.name)
                    }
                }
                .decodeList<Challenge>()
            Result.success(challenges)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPendingForUser(userId: String): Result<List<Challenge>> = withContext(Dispatchers.IO) {
        try {
            val challenges = client.postgrest["challenges"]
                .select {
                    filter {
                        eq("challenged_id", userId)
                        eq("status", ChallengeStatus.PENDING.name)
                    }
                }
                .decodeList<Challenge>()
            Result.success(challenges)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCompletedByUser(userId: String): Result<List<Challenge>> = withContext(Dispatchers.IO) {
        try {
            // First get all challenges for the user, then filter by status to ensure we only get user's challenges
            val allUserChallenges = client.postgrest["challenges"]
                .select {
                    filter {
                        or {
                            eq("challenger_id", userId)
                            eq("challenged_id", userId)
                        }
                    }
                }
                .decodeList<Challenge>()
            
            // Filter by completed/declined/cancelled status in memory
            val completedChallenges = allUserChallenges.filter { challenge ->
                challenge.status == ChallengeStatus.COMPLETED ||
                challenge.status == ChallengeStatus.DECLINED ||
                challenge.status == ChallengeStatus.CANCELLED
            }
            
            Result.success(completedChallenges)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStatus(id: String, status: ChallengeStatus): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["challenges"]
                .update({
                    set("status", status.name)
                }) {
                    filter {
                        eq("id", id)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProgress(id: String, challengerProgress: Double?, challengedProgress: Double?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["challenges"]
                .update({
                    challengerProgress?.let { set("challenger_progress", it) }
                    challengedProgress?.let { set("challenged_progress", it) }
                }) {
                    filter {
                        eq("id", id)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setWinner(id: String, winnerId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["challenges"]
                .update({
                    set("winner_id", winnerId)
                    set("status", ChallengeStatus.COMPLETED.name)
                }) {
                    filter {
                        eq("id", id)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptChallenge(id: String, startDate: Instant, endDate: Instant): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["challenges"]
                .update({
                    set("status", ChallengeStatus.ACTIVE.name)
                    set("start_date", startDate.toString())
                    set("end_date", endDate.toString())
                }) {
                    filter {
                        eq("id", id)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["challenges"]
                .delete {
                    filter {
                        eq("id", id)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

