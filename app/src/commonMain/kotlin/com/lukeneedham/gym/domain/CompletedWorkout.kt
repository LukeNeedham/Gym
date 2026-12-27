package com.lukeneedham.gym.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * A workout that was done. It keeps the name and colour of its day as they were, so that changing or deleting the day in the plan
 * does not change the history.
 */
data class CompletedWorkout(
    /** 0 for a workout that has not been saved yet. */
    val id: Long,
    val dayName: String,
    val color: DayColor,
    val date: LocalDate,
    val sets: List<CompletedSet>,
    /** The time of day the workout was finished, or null for one that was saved before the time was kept. */
    val completedTime: LocalTime? = null,
)
