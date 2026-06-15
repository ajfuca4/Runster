package ca.runster.ui.viewmodels

import ca.runster.domain.DateUtils
import org.junit.Test
import org.junit.Assert.*
import kotlinx.datetime.*

class ProgressLogViewModelTest {

    @Test
    fun `startOfWeek returns Monday when its Monday`() {
        val monday = LocalDate(2025, 1, 6) // Mon
        assertEquals(monday, DateUtils.startOfWeek(monday))
    }

    @Test
    fun `startOfWeek returns Monday when given the middle of the week`() {
        val wednesday = LocalDate(2025, 1, 8) // Wed
        val expectedMonday = LocalDate(2025, 1, 6)
        assertEquals(expectedMonday, DateUtils.startOfWeek(wednesday))
    }

    @Test
    fun `startOfWeek returns Monday when given date at end of week`() {
        val sunday = LocalDate(2025, 1, 12) // Sun
        val expectedMonday = LocalDate(2025, 1, 6)
        assertEquals(expectedMonday, DateUtils.startOfWeek(sunday))
    }
}
