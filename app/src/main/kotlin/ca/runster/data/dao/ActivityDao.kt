package ca.runster.data.dao

import ca.runster.domain.RunActivity
import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.*

//handles all run activity crud operations against supabase
class ActivityDao : IActivityDao {
    private val client = SupabaseClient.client

    override suspend fun add(activity: RunActivity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["run_activities"].upsert(activity)
            Result.success(Unit)
        } catch (e: Exception) {
            val errorDetails = when {
                e.message?.contains("source_check", ignoreCase = true) == true -> {
                    "Database constraint error: The database doesn't allow 'MANUAL' as a source value. " +
                    "Please run this SQL in Supabase: ALTER TABLE run_activities DROP CONSTRAINT IF EXISTS source_check; " +
                    "ALTER TABLE run_activities ADD CONSTRAINT source_check CHECK (source IN ('STRAVA', 'MANUAL'));"
                }
                e.message?.contains("violates", ignoreCase = true) == true -> {
                    "Database constraint violation: ${e.message}"
                }
                else -> e.message ?: "Unknown error occurred"
            }
            
            Result.failure(Exception(errorDetails, e))
        }
    }

    override suspend fun getById(id: String): Result<RunActivity?> = withContext(Dispatchers.IO) {
        try {
            val activity = client.postgrest["run_activities"]
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingleOrNull<RunActivity>()
            
            Result.success(activity)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // fetches all activities for a specific user
    override suspend fun getAllByUser(userId: String): Result<List<RunActivity>> = withContext(Dispatchers.IO) {
        try {
            val activities = client.postgrest["run_activities"]
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeList<RunActivity>()
                
            Result.success(activities)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAll(): Result<List<RunActivity>> = withContext(Dispatchers.IO) {
        try {
            val activities = client.postgrest["run_activities"]
                .select()
                .decodeList<RunActivity>()
            Result.success(activities)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["run_activities"]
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

