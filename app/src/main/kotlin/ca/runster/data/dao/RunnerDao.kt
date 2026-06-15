package ca.runster.data.dao

import ca.runster.domain.Runner
import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RunnerDao : IRunnerDao {
    private val client = SupabaseClient.client

    override suspend fun upsert(runner: Runner): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["runners"].upsert(runner)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun get(id: String): Result<Runner?> = withContext(Dispatchers.IO) {
        try {
            val runner = client.postgrest["runners"]
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingleOrNull<Runner>()
            Result.success(runner)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAll(): Result<List<Runner>> = withContext(Dispatchers.IO) {
        try {
            val runners = client.postgrest["runners"]
                .select()
                .decodeList<Runner>()
            Result.success(runners)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchByName(query: String): Result<List<Runner>> = withContext(Dispatchers.IO) {
        try {
            val runners = client.postgrest["runners"]
                .select {
                    filter {
                        ilike("display_name", "%$query%")
                    }
                }
                .decodeList<Runner>()
            Result.success(runners)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun findByDisplayName(exactName: String): Result<Runner?> = withContext(Dispatchers.IO) {
        try {
            val runners = client.postgrest["runners"]
                .select {
                    filter {
                        eq("display_name", exactName)
                    }
                }
                .decodeList<Runner>()
            val manualRunner = runners.firstOrNull { it.stravaAthleteId == null }
            Result.success(manualRunner)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

