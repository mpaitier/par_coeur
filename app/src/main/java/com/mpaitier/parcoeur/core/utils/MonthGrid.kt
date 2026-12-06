package com.mpaitier.parcoeur.core.utils

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private const val DAYS_IN_WEEK = 7

// Cells of a month calendar, week by week, starting on firstDayOfWeek.
// The cells before the first day and after the last day of the month are null,
// so the list size is always a multiple of 7.
fun monthGrid(month: YearMonth, firstDayOfWeek: DayOfWeek): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val leadingBlanks = (firstDay.dayOfWeek.value - firstDayOfWeek.value + DAYS_IN_WEEK) % DAYS_IN_WEEK
    val days = (1..month.lengthOfMonth()).map { month.atDay(it) }
    val trailingBlanks = (DAYS_IN_WEEK - (leadingBlanks + days.size) % DAYS_IN_WEEK) % DAYS_IN_WEEK
    return List(leadingBlanks) { null } + days + List(trailingBlanks) { null }
}

// Days of the week in display order, starting on firstDayOfWeek
fun weekDays(firstDayOfWeek: DayOfWeek): List<DayOfWeek> =
    (0 until DAYS_IN_WEEK).map { firstDayOfWeek.plus(it.toLong()) }
