package com.lukeneedham.gym.ui.progress

import com.lukeneedham.gym.domain.CompletedWorkout

/** Turns the workouts that were done into the points of the chart. */
object ProgressStateBuilder {

    fun build(workouts: List<CompletedWorkout>, selected: String?, metric: ProgressMetric): ProgressState {
        val exercises = workouts.flatMap { workout -> workout.sets.map { it.exerciseName } }.distinct().sorted()
        // The first exercise until one is picked, and also when the picked one has no workout any more
        val exercise = selected?.takeIf { it in exercises } ?: exercises.firstOrNull()
        val points = workouts.sortedBy { it.date }.mapNotNull { workout ->
            val sets = workout.sets.filter { it.exerciseName == exercise }
            val value = when (metric) {
                ProgressMetric.TopWeight -> sets.mapNotNull { it.weight }.maxOrNull()
                ProgressMetric.TotalReps -> if (sets.isEmpty()) null else sets.sumOf { it.reps }.toDouble()
            }
            value?.let { ProgressPoint(date = workout.date, value = it) }
        }
        return ProgressState(exercises = exercises, selectedExercise = exercise, metric = metric, points = points)
    }
}
