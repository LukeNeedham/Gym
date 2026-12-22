package com.lukeneedham.gym.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.GymRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ProgressViewModel(repository: GymRepository) : ViewModel() {

    private val selectedExercise = MutableStateFlow<String?>(null)
    private val metric = MutableStateFlow(ProgressMetric.TopWeight)

    val uiState: StateFlow<ProgressUiState> = combine(repository.observeWorkouts(), selectedExercise, metric) { workouts, selected, metric ->
        buildState(workouts, selected, metric)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ProgressUiState(exercises = emptyList(), selectedExercise = null, metric = ProgressMetric.TopWeight, points = emptyList()),
    )

    fun onExerciseSelected(exerciseName: String) {
        selectedExercise.value = exerciseName
    }

    fun onMetricSelected(selected: ProgressMetric) {
        metric.value = selected
    }

    private fun buildState(workouts: List<CompletedWorkout>, selected: String?, metric: ProgressMetric): ProgressUiState {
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
        return ProgressUiState(exercises = exercises, selectedExercise = exercise, metric = metric, points = points)
    }
}
