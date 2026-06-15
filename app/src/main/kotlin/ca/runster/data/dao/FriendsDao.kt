package ca.runster.data.dao

import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

//data class representing a friendship relationship in the database
@Serializable
data class Friendship(
    val user_id_a: String,
    val user_id_b: String
)

class FriendsDao : IFriendsDao {
    private val client = SupabaseClient.client

    override suspend fun addFriendship(userIdA: String, userIdB: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val friendship = Friendship(user_id_a = userIdA, user_id_b = userIdB)
            client.postgrest["friendships"].upsert(friendship)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFriendship(userIdA: String, userIdB: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["friendships"]
                .delete {
                    filter {
                        eq("user_id_a", userIdA)
                        eq("user_id_b", userIdB)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFriendshipsAsUserA(userId: String): Result<List<Friendship>> = withContext(Dispatchers.IO) {
        try {
            val friendships = client.postgrest["friendships"]
                .select {
                    filter {
                        eq("user_id_a", userId)
                    }
                }
                .decodeList<Friendship>()
            Result.success(friendships)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFriendshipsAsUserB(userId: String): Result<List<Friendship>> = withContext(Dispatchers.IO) {
        try {
            val friendships = client.postgrest["friendships"]
                .select {
                    filter {
                        eq("user_id_b", userId)
                    }
                }
                .decodeList<Friendship>()
            Result.success(friendships)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFriendship(userIdA: String, userIdB: String): Result<Friendship?> = withContext(Dispatchers.IO) {
        try {
            val friendship = client.postgrest["friendships"]
                .select {
                    filter {
                        eq("user_id_a", userIdA)
                        eq("user_id_b", userIdB)
                    }
                }
                .decodeSingleOrNull<Friendship>()
            Result.success(friendship)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

