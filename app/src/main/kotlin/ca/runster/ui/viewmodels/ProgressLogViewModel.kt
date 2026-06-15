package ca.runster.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import ca.runster.domain.RunActivity
import ca.runster.domain.DateUtils
import ca.runster.data.repositories.ActivityRepository
import ca.runster.data.dao.ActivityDao
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.update

//tracks km ran for a specific day
data class DayProgress(
    val date: LocalDate,
    val kilometers: Double
)

//weekly progress with breakdown by day
data class WeekProgress(
    val start: LocalDate,
    val goalKm: Double,
    val days: List<ca.runster.ui.viewmodels.DayProgress>
) {
    val totalKm: Double = days.sumOf { it.kilometers }
}

// activity data formatted for display in the progress log
data class ActivityItem(
    val title: String,
    val date: LocalDate,
    val distanceKm: Double,
    val durationMin: Int,
    val happinessGain: Int,
    val xpGain: Int,
    val source: String = "Run"
)


// loads and displays user's run history with weekly breakdown
class ProgressLogViewModel : ViewModel() {
    
    private val activityRepository = ActivityRepository(ActivityDao())
    
    private val _activities = MutableStateFlow<List<ActivityItem>>(emptyList())
    val activities: StateFlow<List<ActivityItem>> = _activities.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun startOfWeek(date: LocalDate): LocalDate = DateUtils.startOfWeek(date)

    fun loadActivities(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val runActivities = activityRepository.getAllActivitiesByUser(userId)
                val activityItems = runActivities.map { runActivity ->
                    convertToActivityItem(runActivity)
                }
                _activities.value = activityItems
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshActivities(userId: String) {
        loadActivities(userId)
    }
    
//converts domain RunActivity to ui-friendly ActivityItem
    private fun convertToActivityItem(runActivity: RunActivity): ActivityItem {
        val date = runActivity.startTimeUtc.toLocalDateTime(TimeZone.UTC).date
        
        val happinessGain = (runActivity.distanceKm * 2).roundToInt().coerceAtLeast(5)
        val xpGain = (runActivity.distanceKm * 3).roundToInt().coerceAtLeast(8)
        
        val title = when (runActivity.source) {
            ca.runster.domain.ActivitySource.MANUAL -> "Manual Run"
            ca.runster.domain.ActivitySource.STRAVA -> "Strava Run"
            else -> "Run"
        }
        
        return ActivityItem(
            title = title,
            date = date,
            distanceKm = runActivity.distanceKm,
            durationMin = runActivity.movingTimeMin,
            happinessGain = happinessGain,
            xpGain = xpGain,
            source = runActivity.source.name
        )
    }

    // sums up total km with formatting to 2 decimal places
    fun calcTotal(activities: List<ActivityItem>): Double {
        return activities.sumOf { it.distanceKm }
            .let { String.format("%.2f", it).toDouble() }
    }
    
    fun getWeekProgress(userId: String, weekStart: LocalDate, goalKm: Double = 20.0): WeekProgress {
        val weekEnd = weekStart.plus(DatePeriod(days = 6))
        val weekActivities = _activities.value.filter { activity ->
            activity.date >= weekStart && activity.date <= weekEnd
        }
        
        val kmByDate = weekActivities.groupBy { it.date }
            .mapValues { (_, activities) -> activities.sumOf { it.distanceKm } }
        
        val days = (0..6).map { offset ->
            val date = weekStart.plus(DatePeriod(days = offset))
            val kilometers = kmByDate[date] ?: 0.0
            DayProgress(date = date, kilometers = kilometers)
        }
        
        return WeekProgress(start = weekStart, goalKm = goalKm, days = days)
    }
}