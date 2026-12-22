package com.lukeneedham.gym.ui.plan

import com.lukeneedham.gym.ui.components.DaySummary

data class PlanUiState(
    val days: List<DaySummary>,
    /** What was typed in the field for a new day. */
    val newDayName: String,
) {
    val canAddDay: Boolean get() = newDayName.isNotBlank()
}
