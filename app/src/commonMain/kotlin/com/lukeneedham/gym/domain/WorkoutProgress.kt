package com.lukeneedham.gym.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

/**
 * A workout that is in progress: where it is in its day and the sets done so far. It is saved after every set, so that it survives
 * leaving the app, and becomes a [CompletedWorkout] only when it is finished. Like a completed workout, it keeps the name and colour
 * of its day, so that changing the plan in the meantime does not lose it.
 */
@Serializable
data class WorkoutProgress(
    val dayId: Long,
    val dayName: String,
    val color: DayColor,
    /** The day the workout was started. */
    val date: LocalDate,
    /** The exercise of the day that is being done, counted from 0. */
    val exerciseIndex: Int,
    /** The set of that exercise that is being done, counted from 1. */
    val setNumber: Int,
    val sets: List<CompletedSet>,
    /**
     * The ids of the exercises that are finished (or skipped). The exercises can be done in any order, so this is not the same as the
     * ones before [exerciseIndex]. A workout saved before it existed has none, and the exercises before [exerciseIndex] count as done.
     */
    val completedExerciseIds: List<Long> = emptyList(),
    /** The time of day the workout was started. A workout saved before it was kept has none. */
    val startedTime: LocalTime? = null,
)
