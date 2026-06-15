package ca.runster.data.repositories

import ca.runster.data.dao.IRunnerDao
import ca.runster.domain.Runner
import ca.runster.domain.RunnerModel

class RunnerRepository(
    private val runnerDao: IRunnerDao,
    private val runnerModel: RunnerModel = RunnerModel()
) : IRunnerRepository {
    
    override suspend fun getRunner(id: String): Runner? {
        return runnerDao.get(id).getOrNull()
    }
    
    override suspend fun saveRunner(runner: Runner) {
        runnerDao.upsert(runner).getOrThrow()
    }
    
    override suspend fun updateWeeklyGoal(id: String, km: Double) {
        // Get current runner from DAO (data access)
        val current = runnerDao.get(id).getOrNull() ?: return
        // Use domain model for business logic (validation: km.coerceAtLeast(0.01))
        val updated = runnerModel.setWeeklyGoalForRunner(current, km)
        // Persist updated runner via DAO (data access)
        runnerDao.upsert(updated).getOrThrow()
    }
    
    override suspend fun getAllRunners(): List<Runner> {
        return runnerDao.getAll().getOrElse { emptyList() }
    }
    
    override suspend fun searchUsersByName(query: String): List<Runner> {
        return runnerDao.searchByName(query).getOrElse { emptyList() }
    }
    
    override suspend fun findRunnerByDisplayName(exactName: String): Runner? {
        return runnerDao.findByDisplayName(exactName).getOrNull()
    }
}
