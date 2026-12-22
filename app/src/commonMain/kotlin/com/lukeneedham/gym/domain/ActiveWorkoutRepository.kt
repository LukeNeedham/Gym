package com.lukeneedham.gym.domain

/** Keeps the one workout that is in progress, if any, until it is finished or discarded. */
interface ActiveWorkoutRepository {

    /** The workout in progress, or null when there is none. */
    suspend fun get(): WorkoutProgress?

    /** Replaces the workout in progress. */
    suspend fun save(progress: WorkoutProgress)

    suspend fun clear()
}
