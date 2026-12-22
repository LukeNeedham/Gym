package com.lukeneedham.gym

import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.domain.PlannedExercise
import com.lukeneedham.gym.domain.WorkoutDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A repository that keeps everything in memory, for the tests of the ViewModels. */
class FakeGymRepository(days: List<WorkoutDay> = emptyList()) : GymRepository {

    val days = MutableStateFlow(days)
    val workouts = MutableStateFlow<List<CompletedWorkout>>(emptyList())

    /** The weights that were last used, by exercise name. */
    val lastWeights = mutableMapOf<String, Double>()

    override fun observeDays(): Flow<List<WorkoutDay>> = days

    override fun observeDay(dayId: Long): Flow<WorkoutDay?> = days.map { list -> list.firstOrNull { it.id == dayId } }

    override suspend fun getDay(dayId: Long): WorkoutDay? = days.value.firstOrNull { it.id == dayId }

    override suspend fun addDay(name: String, color: DayColor): Long {
        val id = (days.value.maxOfOrNull { it.id } ?: 0) + 1
        days.value += WorkoutDay(id = id, name = name, color = color, exercises = emptyList())
        return id
    }

    override suspend fun updateDay(dayId: Long, name: String, color: DayColor) {
        days.value = days.value.map { if (it.id == dayId) it.copy(name = name, color = color) else it }
    }

    override suspend fun deleteDay(dayId: Long) {
        days.value = days.value.filterNot { it.id == dayId }
    }

    override suspend fun saveExercise(exercise: PlannedExercise) {
        days.value = days.value.map { day ->
            if (day.id != exercise.dayId) return@map day
            val saved = if (exercise.id == 0L) exercise.copy(id = (day.exercises.maxOfOrNull { it.id } ?: 0) + 1) else exercise
            val exists = day.exercises.any { it.id == saved.id }
            day.copy(exercises = if (exists) day.exercises.map { if (it.id == saved.id) saved else it } else day.exercises + saved)
        }
    }

    override suspend fun saveInstructions(exerciseId: Long, instructions: List<String>) {
        days.value = days.value.map { day ->
            day.copy(exercises = day.exercises.map { if (it.id == exerciseId) it.copy(instructions = instructions) else it })
        }
    }

    override suspend fun deleteExercise(exerciseId: Long) {
        days.value = days.value.map { day -> day.copy(exercises = day.exercises.filterNot { it.id == exerciseId }) }
    }

    override suspend fun lastWeight(exerciseName: String): Double? = lastWeights[exerciseName]

    override suspend fun saveWorkout(workout: CompletedWorkout) {
        workouts.value += workout.copy(id = workouts.value.size + 1L)
        workout.sets.forEach { set -> set.weight?.let { lastWeights[set.exerciseName] = it } }
    }

    override suspend fun deleteWorkout(workoutId: Long) {
        workouts.value = workouts.value.filterNot { it.id == workoutId }
    }

    override fun observeWorkouts(): Flow<List<CompletedWorkout>> = workouts
}
