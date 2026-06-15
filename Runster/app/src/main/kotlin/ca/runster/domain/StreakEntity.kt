package ca.runster.domain

import java.time.LocalDate

data class Streak(
    val userId: String,
    val currentDays: Int,
    val longestDays: Int,
    val lastRunDate: LocalDate?
)
