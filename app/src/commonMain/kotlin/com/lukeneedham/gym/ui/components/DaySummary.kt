package com.lukeneedham.gym.ui.components

import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.WorkoutDay

/** A day of the plan as a list shows it. */
data class DaySummary(
    val id: Long,
    val name: String,
    val color: DayColor,
    val exerciseCount: Int,
)

fun WorkoutDay.toSummary() = DaySummary(id = id, name = name, color = color, exerciseCount = exercises.size)
