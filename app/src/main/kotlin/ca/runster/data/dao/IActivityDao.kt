package ca.runster.data.dao

import ca.runster.domain.RunActivity
import kotlinx.datetime.LocalDate

interface IActivityDao {
    suspend fun add(activity: RunActivity): Result<Unit>
    suspend fun getById(id: String): Result<RunActivity?>
    suspend fun getAll(): Result<List<RunActivity>>
    suspend fun getAllByUser(userId: String): Result<List<RunActivity>>
    suspend fun delete(id: String): Result<Unit>
}

