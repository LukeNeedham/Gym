package com.lukeneedham.gym.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class GymDao {

    @Query("SELECT * FROM workout_day ORDER BY id")
    abstract fun observeDays(): Flow<List<DayEntity>>

    @Query("SELECT * FROM planned_exercise ORDER BY id")
    abstract fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM workout_day WHERE id = :dayId")
    abstract suspend fun getDay(dayId: Long): DayEntity?

    @Query("SELECT * FROM planned_exercise WHERE dayId = :dayId ORDER BY id")
    abstract suspend fun getExercises(dayId: Long): List<ExerciseEntity>

    @Insert
    abstract suspend fun insertDay(day: DayEntity): Long

    @Update
    abstract suspend fun updateDay(day: DayEntity)

    @Query("DELETE FROM workout_day WHERE id = :dayId")
    abstract suspend fun deleteDayRow(dayId: Long)

    @Query("DELETE FROM planned_exercise WHERE dayId = :dayId")
    abstract suspend fun deleteExercisesOfDay(dayId: Long)

    @Transaction
    open suspend fun deleteDay(dayId: Long) {
        deleteExercisesOfDay(dayId)
        deleteDayRow(dayId)
    }

    @Upsert
    abstract suspend fun upsertExercise(exercise: ExerciseEntity)

    @Query("UPDATE planned_exercise SET instructions = :instructions WHERE id = :exerciseId")
    abstract suspend fun updateInstructions(exerciseId: Long, instructions: String)

    @Query("DELETE FROM planned_exercise WHERE id = :exerciseId")
    abstract suspend fun deleteExercise(exerciseId: Long)

    @Query("SELECT weight FROM workout_set WHERE exerciseName = :exerciseName AND weight IS NOT NULL ORDER BY id DESC LIMIT 1")
    abstract suspend fun lastWeight(exerciseName: String): Double?

    @Query("SELECT * FROM workout ORDER BY date, id")
    abstract fun observeWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workout_set ORDER BY id")
    abstract fun observeSets(): Flow<List<WorkoutSetEntity>>

    @Insert
    abstract suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert
    abstract suspend fun insertSets(sets: List<WorkoutSetEntity>)

    /** Saves the workout and its sets together: either all of them are there, or none. */
    @Transaction
    open suspend fun insertWorkoutWithSets(workout: WorkoutEntity, sets: List<WorkoutSetEntity>) {
        val workoutId = insertWorkout(workout)
        insertSets(sets.map { it.copy(workoutId = workoutId) })
    }

    @Query("DELETE FROM workout WHERE id = :workoutId")
    abstract suspend fun deleteWorkoutRow(workoutId: Long)

    @Query("DELETE FROM workout_set WHERE workoutId = :workoutId")
    abstract suspend fun deleteSetsOfWorkout(workoutId: Long)

    @Transaction
    open suspend fun deleteWorkout(workoutId: Long) {
        deleteSetsOfWorkout(workoutId)
        deleteWorkoutRow(workoutId)
    }

    @Query("SELECT * FROM active_workout WHERE id = ${ActiveWorkoutEntity.singleId}")
    abstract suspend fun getActiveWorkout(): ActiveWorkoutEntity?

    @Upsert
    abstract suspend fun upsertActiveWorkout(workout: ActiveWorkoutEntity)

    @Query("DELETE FROM active_workout")
    abstract suspend fun deleteActiveWorkout()
}
