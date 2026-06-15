package ca.runster.data.dao

import ca.runster.domain.Avatar

interface IAvatarDao {
    suspend fun get(userId: String): Result<Avatar?>
    suspend fun upsert(avatar: Avatar): Result<Unit>
}
