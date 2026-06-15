package ca.runster.data.repositories

import ca.runster.domain.Streak
import kotlinx.datetime.LocalDate

interface IStreakRepository {
    suspend fun updateStreak(userId: String, weekStart: LocalDate): Streak
    suspend fun getStreak(userId: String): Streak
}
