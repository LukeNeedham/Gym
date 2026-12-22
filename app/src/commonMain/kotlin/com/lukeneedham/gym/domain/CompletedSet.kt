package com.lukeneedham.gym.domain

import kotlinx.serialization.Serializable

/** One set that was done in a workout. The weight is empty for an exercise without one. */
@Serializable
data class CompletedSet(
    val exerciseName: String,
    /** Counted from 1 within the exercise. */
    val setNumber: Int,
    val reps: Int,
    val weight: Double?,
)
