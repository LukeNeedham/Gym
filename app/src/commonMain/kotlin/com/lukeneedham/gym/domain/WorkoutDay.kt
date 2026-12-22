package com.lukeneedham.gym.domain

/** A day of the plan (push day, pull day) with its exercises in the order they are done. */
data class WorkoutDay(
    val id: Long,
    val name: String,
    val color: DayColor,
    val exercises: List<PlannedExercise>,
)
