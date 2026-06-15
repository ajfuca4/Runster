package ca.runster.data.dao

import ca.runster.domain.Streak

interface IStreakDao {
    suspend fun get(userId: String): Result<Streak?>
    suspend fun upsert(streak: Streak): Result<Unit>
}
