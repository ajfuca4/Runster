package ca.runster.domain

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

object DateUtils {
    /**
     * Returns the Monday of the week containing the given date.
     * Week starts on Monday (ISO standard).
     */
    fun startOfWeek(date: LocalDate): LocalDate {
        val dayOfWeek = date.dayOfWeek.value
        return date.minus(DatePeriod(days = dayOfWeek - 1))
    }
}



