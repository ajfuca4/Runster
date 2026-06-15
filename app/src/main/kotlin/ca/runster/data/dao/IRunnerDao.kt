package ca.runster.data.dao

import ca.runster.domain.Runner

interface IRunnerDao {
    suspend fun upsert(runner: Runner): Result<Unit>
    suspend fun get(id: String): Result<Runner?>
    suspend fun getAll(): Result<List<Runner>>
    suspend fun searchByName(query: String): Result<List<Runner>>
    suspend fun findByDisplayName(exactName: String): Result<Runner?>
}

