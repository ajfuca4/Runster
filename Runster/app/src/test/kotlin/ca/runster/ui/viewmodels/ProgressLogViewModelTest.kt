package ca.runster.ui.viewmodels

import ca.runster.domain.*
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate
import ca.runster.ui.viewmodels.ProgressLogViewModel

class ProgressLogViewModelTest {

    val vm = ProgressLogViewModel()

    @Test
    fun `startOfWeek returns Monday when its Monday`() {
        val monday = LocalDate.of(2025, 1, 6) // Mon
        assertEquals(monday, vm.startOfWeek(monday))
    }

    @Test
    fun `startOfWeek returns Monday when given the middle of the week`() {
        val wednesday = LocalDate.of(2025, 1, 8) // Wed
        val expectedMonday = LocalDate.of(2025, 1, 6)
        assertEquals(expectedMonday, vm.startOfWeek(wednesday))
    }

    @Test
    fun `startOfWeek returns Monday when given date at end of week`() {
        val sunday = LocalDate.of(2025, 1, 12) // Sun
        val expectedMonday = LocalDate.of(2025, 1, 6)
        assertEquals(expectedMonday, vm.startOfWeek(sunday))
    }
}