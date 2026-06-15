package ca.runster.data.dao

import ca.runster.domain.Avatar
import ca.runster.domain.AvatarMood
import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock

class AvatarDao : IAvatarDao {
    private val client = SupabaseClient.client

    override suspend fun get(userId: String): Result<Avatar?> = withContext(Dispatchers.IO) {
        try {
            val avatar = client.postgrest["avatars"]
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeSingleOrNull<Avatar>()
            
            Result.success(avatar)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun upsert(avatar: Avatar): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["avatars"].upsert(avatar)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

