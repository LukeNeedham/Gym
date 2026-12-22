package com.lukeneedham.gym.domain

/**
 * An exercise of a day in the plan. [baselineWeight] is only where the weight starts: once the exercise has been done, the last
 * weight that was used takes over.
 */
data class PlannedExercise(
    /** 0 for an exercise that has not been saved yet. */
    val id: Long,
    val dayId: Long,
    val name: String,
    val sets: Int,
    val reps: Int,
    val baselineWeight: Double?,
    /** Notes for doing the exercise right: the angle of the bench, the form, the height of the cable. Each one is a line. */
    val instructions: List<String> = emptyList(),
)
