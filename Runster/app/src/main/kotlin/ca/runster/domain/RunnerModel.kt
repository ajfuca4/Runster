package ca.runster.domain

class RunnerModel {
    private val runners: MutableMap<String, Runner> = mutableMapOf()

    fun upsert(runner: Runner) { runners[runner.id] = runner }
    fun get(id: String): Runner? = runners[id]
    fun setWeeklyGoal(id: String, km: Double) {
        val r = get(id) ?: return
        upsert(r.copy(weeklyGoalKm = km.coerceAtLeast(0.01)))
    }
}
