package com.mpaitier.parcoeur.core.utils

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthGridTest {
    @Test
    fun `december 2026 starts on a tuesday, after one blank cell`() {
        val grid = monthGrid(YearMonth.of(2026, 12), DayOfWeek.MONDAY)

        assertNull(grid[0])
        assertEquals(LocalDate.of(2026, 12, 1), grid[1])
        assertEquals(LocalDate.of(2026, 12, 31), grid.filterNotNull().last())
        assertEquals(0, grid.size % 7)
    }

    @Test
    fun `a month starting on the first day of the week has no leading blank`() {
        // February 2027 starts on a Monday and has exactly 4 weeks
        val grid = monthGrid(YearMonth.of(2027, 2), DayOfWeek.MONDAY)

        assertEquals(LocalDate.of(2027, 2, 1), grid.first())
        assertEquals(28, grid.size)
    }

    @Test
    fun `week days follow the first day of the week`() {
        assertEquals(DayOfWeek.SUNDAY, weekDays(DayOfWeek.MONDAY).last())
        assertEquals(DayOfWeek.SATURDAY, weekDays(DayOfWeek.SUNDAY).last())
    }
}
