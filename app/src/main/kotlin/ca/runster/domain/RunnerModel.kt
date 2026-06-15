package ca.runster.domain

class RunnerModel {

    //set the weekly goal for a runner 
    fun setWeeklyGoalForRunner(runner: Runner, km: Double): Runner {
        return runner.copy(weeklyGoalKm = km.coerceAtLeast(0.01))
    }
}
