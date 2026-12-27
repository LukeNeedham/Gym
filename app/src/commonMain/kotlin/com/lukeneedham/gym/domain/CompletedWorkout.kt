package com.lukeneedham.gym.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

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
    /** The time of day the workout was started, or null for one that was saved before the time was kept. */
    val startedTime: LocalTime? = null,
    /** The time of day the workout was finished, or null for one that was saved before the time was kept. */
    val completedTime: LocalTime? = null,
) {

    /** How long the workout took, or null when a time is missing. A workout that ends before it starts ran past midnight. */
    val duration: Duration?
        get() {
            val start = startedTime ?: return null
            val end = completedTime ?: return null
            val minutes = (end.toSecondOfDay() - start.toSecondOfDay()) / 60
            return (if (minutes < 0) minutes + 24 * 60 else minutes).minutes
        }
}
