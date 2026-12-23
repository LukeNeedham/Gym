package com.lukeneedham.gym.ui.calendar

import com.lukeneedham.gym.domain.CompletedWorkout
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Lays the workouts that were done out on the month that is looked at. */
object CalendarStateBuilder {

    fun build(workouts: List<CompletedWorkout>, selection: CalendarSelection, today: LocalDate): CalendarState {
        val first = selection.month
        val daysInMonth = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).dayOfMonth
        val workoutsByDate = workouts.groupBy { it.date }
        val days = (1..daysInMonth).map { dayOfMonth ->
            val date = LocalDate(first.year, first.month, dayOfMonth)
            CalendarDay(
                dayOfMonth = dayOfMonth,
                color = workoutsByDate[date]?.firstOrNull()?.color,
                isToday = date == today,
                isSelected = date == selection.selected,
            )
        }
        return CalendarState(
            year = first.year,
            monthIndex = first.month.ordinal,
            // Monday is the first day of the week, and the first entry of DayOfWeek
            leadingBlanks = first.dayOfWeek.ordinal,
            days = days,
            selectedDate = selection.selected,
            selectedWorkouts = workoutsByDate[selection.selected].orEmpty(),
        )
    }
}
