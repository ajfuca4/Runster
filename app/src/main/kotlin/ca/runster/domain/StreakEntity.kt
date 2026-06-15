package ca.runster.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.datetime.LocalDate

@Serializable
data class Streak(
    @SerialName("user_id")
    val userId: String,
    @SerialName("current_days")
    val currentDays: Int,
    @SerialName("longest_days")
    val longestDays: Int,
    @SerialName("last_run_date")
    val lastRunDate: LocalDate?
)
