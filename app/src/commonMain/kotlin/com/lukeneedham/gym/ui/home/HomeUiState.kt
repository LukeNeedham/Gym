package com.lukeneedham.gym.ui.home

import com.lukeneedham.gym.ui.components.DaySummary

data class HomeUiState(
    /** The days of the plan, as an overview: a workout is started from the sheet at the bottom of the app. */
    val days: List<DaySummary>,
)
