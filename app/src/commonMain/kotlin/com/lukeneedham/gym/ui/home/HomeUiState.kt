package com.lukeneedham.gym.ui.home

import com.lukeneedham.gym.ui.components.DaySummary

data class HomeUiState(
    /** The days of the plan: tapping one starts a workout. */
    val days: List<DaySummary>,
)
