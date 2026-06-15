package ca.runster

import ca.runster.domain.DateUtils
import org.junit.Assert.*
import org.junit.Test
import kotlinx.datetime.LocalDate

class DateUtilsTest {

    @Test
    fun startOfWeek_monday_returnsSameDay() {
        val monday = LocalDate(2025, 1, 6)
        val result = DateUtils.startOfWeek(monday)
        assertEquals(monday, result)
    }

    @Test
    fun startOfWeek_tuesday_returnsMonday() {
        val tuesday = LocalDate(2025, 1, 7)
        val expected = LocalDate(2025, 1, 6)
        val result = DateUtils.startOfWeek(tuesday)
        assertEquals(expected, result)
    }

    @Test
    fun startOfWeek_wednesday_returnsMonday() {
        val wednesday = LocalDate(2025, 1, 8)
        val expected = LocalDate(2025, 1, 6)
        val result = DateUtils.startOfWeek(wednesday)
        assertEquals(expected, result)
    }

    @Test
    fun startOfWeek_sunday_returnsMonday() {
        val sunday = LocalDate(2025, 1, 12)
        val expected = LocalDate(2025, 1, 6)
        val result = DateUtils.startOfWeek(sunday)
        assertEquals(expected, result)
    }

    @Test
    fun startOfWeek_crossingMonthBoundary() {
        val wednesday = LocalDate(2025, 2, 5)
        val expected = LocalDate(2025, 2, 3)
        val result = DateUtils.startOfWeek(wednesday)
        assertEquals(expected, result)
    }

    @Test
    fun startOfWeek_crossingYearBoundary() {
        val thursday = LocalDate(2025, 1, 2)
        val expected = LocalDate(2024, 12, 30)
        val result = DateUtils.startOfWeek(thursday)
        assertEquals(expected, result)
    }
}



