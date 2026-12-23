package com.lukeneedham.gym.ui.calendar

import com.lukeneedham.gym.domain.DayColor

data class CalendarDay(
    val dayOfMonth: Int,
    /** The colour of the workout done that day, or null when there was none. */
    val color: DayColor?,
    val isToday: Boolean,
    val isSelected: Boolean,
)
