package com.lukeneedham.gym.ui.calendar

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.plus

/** What the person looks at in the calendar: a month (its 1st) and a day. */
data class CalendarSelection(val month: LocalDate, val selected: LocalDate) {

    fun moveMonth(months: Int, today: LocalDate): CalendarSelection {
        val moved = month.plus(months, DateTimeUnit.MONTH)
        // Today when it is in the month, otherwise the 1st: something is always selected
        val isThisMonth = moved.year == today.year && moved.month == today.month
        return CalendarSelection(month = moved, selected = if (isThisMonth) today else moved)
    }

    /** This selection when its month is from [earliest] to [latest], otherwise moved to the nearest of the two. */
    fun within(earliest: LocalDate, latest: LocalDate, today: LocalDate): CalendarSelection {
        val months = month.monthsUntil(month.coerceIn(earliest, latest))
        return if (months == 0) this else moveMonth(months, today)
    }

    fun selectDay(dayOfMonth: Int) = copy(selected = LocalDate(month.year, month.month, dayOfMonth))

    companion object {
        fun of(today: LocalDate) = CalendarSelection(month = LocalDate(today.year, today.month, 1), selected = today)
    }
}
