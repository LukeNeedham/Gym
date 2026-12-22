package com.lukeneedham.gym.domain

import kotlinx.coroutines.flow.Flow

/** Everything the app stores: the plan (days and their exercises) and the workouts that were done. */
interface GymRepository {

    fun observeDays(): Flow<List<WorkoutDay>>

    /** Emits null when the day does not exist (any more). */
    fun observeDay(dayId: Long): Flow<WorkoutDay?>

    suspend fun getDay(dayId: Long): WorkoutDay?

    /** Returns the id of the new day. */
    suspend fun addDay(name: String, color: DayColor): Long

    suspend fun updateDay(dayId: Long, name: String, color: DayColor)

    /** Deletes the day and its exercises. The workouts that were done on it stay. */
    suspend fun deleteDay(dayId: Long)

    /** Adds the exercise when its id is 0, otherwise changes it. */
    suspend fun saveExercise(exercise: PlannedExercise)

    /** Replaces the instructions of the exercise: blank ones are dropped. Used during a workout too, so it does not touch the rest. */
    suspend fun saveInstructions(exerciseId: Long, instructions: List<String>)

    suspend fun deleteExercise(exerciseId: Long)

    /** The weight of the last set that was done of the exercise, or null if it never was (or had no weight). */
    suspend fun lastWeight(exerciseName: String): Double?

    suspend fun saveWorkout(workout: CompletedWorkout)

    suspend fun deleteWorkout(workoutId: Long)

    /** All workouts, the oldest first. */
    fun observeWorkouts(): Flow<List<CompletedWorkout>>
}
