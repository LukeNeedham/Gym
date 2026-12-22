package com.lukeneedham.gym.ui.calendar

import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import kotlinx.datetime.LocalDate

data class CalendarUiState(
    val year: Int,
    /** 0 for January. */
    val monthIndex: Int,
    /** Empty cells before the 1st: the weeks start on Monday. */
    val leadingBlanks: Int,
    val days: List<CalendarDay>,
    val selectedDate: LocalDate,
    /** The workouts done on the selected day. */
    val selectedWorkouts: List<CompletedWorkout>,
)

data class CalendarDay(
    val dayOfMonth: Int,
    /** The colour of the workout done that day, or null when there was none. */
    val color: DayColor?,
    val isToday: Boolean,
    val isSelected: Boolean,
)
