package ca.runster.data.dao

import ca.runster.domain.WeeklyGoal
import ca.runster.data.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class GoalDao : IGoalDao {
    private val client = SupabaseClient.client

    override suspend fun get(userId: String, weekStart: LocalDate): Result<WeeklyGoal?> = withContext(Dispatchers.IO) {
        try {
            val goal = client.postgrest["weekly_goals"]
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("week_start", weekStart.toString())
                    }
                }
                .decodeSingleOrNull<WeeklyGoal>()
            Result.success(goal)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun upsert(goal: WeeklyGoal): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["weekly_goals"].upsert(goal)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAchievedCount(userId: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val count = client.postgrest["weekly_goals"]
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("status", "ACHIEVED")
                    }
                }
                .decodeList<WeeklyGoal>()
                .size
            Result.success(count)
        } catch (e: Exception) {
            Result.success(0)
        }
    }
}

