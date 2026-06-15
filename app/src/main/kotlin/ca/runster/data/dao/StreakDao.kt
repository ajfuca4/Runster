package ca.runster.data.dao

import ca.runster.domain.Streak
import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StreakDao : IStreakDao {
    private val client = SupabaseClient.client

    override suspend fun get(userId: String): Result<Streak?> = withContext(Dispatchers.IO) {
        try {
            val streak = client.postgrest["streaks"]
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeSingleOrNull<Streak>()
            Result.success(streak)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun upsert(streak: Streak): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["streaks"].upsert(streak)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

