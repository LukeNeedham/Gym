package com.lukeneedham.gym.ui.calendar

import com.lukeneedham.gym.domain.CompletedWorkout
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Lays the workouts that were done out on the month that is looked at. */
object CalendarStateBuilder {

    fun build(workouts: List<CompletedWorkout>, selection: CalendarSelection, today: LocalDate): CalendarState {
        // The calendar goes from the month of the first workout to the current one
        val currentMonth = CalendarSelection.of(today).month
        val firstWorkoutMonth = workouts.minOfOrNull { it.date }?.let { CalendarSelection.of(it).month }
        val earliestMonth = minOf(firstWorkoutMonth ?: currentMonth, currentMonth)
        // The month that is looked at can fall outside, when the first workout is deleted
        val shown = selection.within(earliestMonth, currentMonth, today)
        val first = shown.month
        val daysInMonth = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).dayOfMonth
        val workoutsByDate = workouts.groupBy { it.date }
        val days = (1..daysInMonth).map { dayOfMonth ->
            val date = LocalDate(first.year, first.month, dayOfMonth)
            CalendarDay(
                dayOfMonth = dayOfMonth,
                color = workoutsByDate[date]?.firstOrNull()?.color,
                isToday = date == today,
                isSelected = date == shown.selected,
            )
        }
        return CalendarState(
            year = first.year,
            monthIndex = first.month.ordinal,
            // Monday is the first day of the week, and the first entry of DayOfWeek
            leadingBlanks = first.dayOfWeek.ordinal,
            days = days,
            selectedDate = shown.selected,
            selectedWorkouts = workoutsByDate[shown.selected].orEmpty(),
            selection = shown,
            canGoPrevious = first > earliestMonth,
            canGoNext = first < currentMonth,
        )
    }
}
