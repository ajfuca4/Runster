package ca.runster.ui.viewmodels

import java.time.LocalDate

data class DayProgress(
    val date: LocalDate,
    val kilometers: Double
)

data class WeekProgress(
    val start: LocalDate,
    val goalKm: Double,
    val days: List<ca.runster.ui.viewmodels.DayProgress>
) {
    val totalKm: Double = days.sumOf { it.kilometers }
}

data class ActivityItem(
    val title: String,
    val date: LocalDate,
    val distanceKm: Double,
    val durationMin: Int,
    val happinessGain: Int,
    val xpGain: Int
)


class ProgressLogViewModel {

      fun startOfWeek(date: LocalDate): LocalDate {
        val dayOfWeek = date.dayOfWeek.value
        return date.minusDays((dayOfWeek - 1).toLong())
      }

     fun sampleWeek(weekStart: LocalDate): WeekProgress {
        val randomish = (weekStart.dayOfYear % 5)
        val goal = 20.0 + randomish * 2
        val days = (0..6).map { offset ->
            val d = weekStart.plusDays(offset.toLong())
            val km = when ((offset + randomish) % 7) {
                0 -> 0.0
                1 -> 3.2
                2 -> 5.0
                3 -> 0.0
                4 -> 4.5
                5 -> 7.3
                else -> 2.0
            }
            DayProgress(date = d, kilometers = km)
        }
        return WeekProgress(start = weekStart, goalKm = goal, days = days)
    }

     fun buildActivitiesFromWeek(week: WeekProgress): List<ActivityItem> {
        val paceMinPerKm = 6.0
        val nonZero = week.days.filter { it.kilometers > 0 }
        return nonZero.sortedByDescending { it.date }.map { day ->
            val durationMin = (day.kilometers * paceMinPerKm).toInt().coerceAtLeast(15)
            ActivityItem(
                title = "Run",
                date = day.date,
                distanceKm = day.kilometers,
                durationMin = durationMin,
                happinessGain = (day.kilometers * 2).toInt().coerceAtLeast(5),
                xpGain = (day.kilometers * 3).toInt().coerceAtLeast(8)
            )
        }
    }
}