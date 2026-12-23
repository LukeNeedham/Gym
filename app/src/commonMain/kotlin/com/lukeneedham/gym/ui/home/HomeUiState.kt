package com.lukeneedham.gym.ui.home

import com.lukeneedham.gym.ui.calendar.CalendarState
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.progress.ProgressState

data class HomeUiState(
    /** The workouts of the plan: one is started from the sheet at the bottom of the app. */
    val days: List<DaySummary>,
    val progress: ProgressState,
    val calendar: CalendarState,
)
