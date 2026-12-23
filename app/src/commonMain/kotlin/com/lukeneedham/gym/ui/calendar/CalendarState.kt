package com.lukeneedham.gym.ui.calendar

import com.lukeneedham.gym.domain.CompletedWorkout
import kotlinx.datetime.LocalDate

/** What the [CalendarSection] shows. */
data class CalendarState(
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
