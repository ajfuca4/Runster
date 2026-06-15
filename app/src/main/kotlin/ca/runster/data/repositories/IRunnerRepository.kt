package ca.runster.data.repositories

import ca.runster.domain.Runner

interface IRunnerRepository {
    suspend fun getRunner(id: String): Runner?
    suspend fun saveRunner(runner: Runner)
    suspend fun updateWeeklyGoal(id: String, km: Double)
    suspend fun getAllRunners(): List<Runner>
    suspend fun searchUsersByName(query: String): List<Runner>
    suspend fun findRunnerByDisplayName(exactName: String): Runner?
}

