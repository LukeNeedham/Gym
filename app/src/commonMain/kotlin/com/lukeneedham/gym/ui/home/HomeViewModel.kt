package com.lukeneedham.gym.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DateProvider
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.domain.WorkoutDay
import com.lukeneedham.gym.ui.calendar.CalendarSelection
import com.lukeneedham.gym.ui.calendar.CalendarStateBuilder
import com.lukeneedham.gym.ui.components.toSummary
import com.lukeneedham.gym.ui.progress.ProgressMetric
import com.lukeneedham.gym.ui.progress.ProgressStateBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: GymRepository,
    dateProvider: DateProvider,
) : ViewModel() {

    private val today = dateProvider.today()

    /** What was picked for the chart: no exercise means the first one. */
    private data class ChartSelection(val exercise: String?, val metric: ProgressMetric)

    private val chart = MutableStateFlow(ChartSelection(exercise = null, metric = ProgressMetric.TopWeight))
    private val calendar = MutableStateFlow(CalendarSelection.of(today))

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeDays(),
        repository.observeWorkouts(),
        chart,
        calendar,
    ) { days, workouts, chartSelection, calendarSelection ->
        buildState(days, workouts, chartSelection, calendarSelection)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), buildState(emptyList(), emptyList(), chart.value, calendar.value))

    fun onExerciseSelected(exerciseName: String) {
        chart.update { it.copy(exercise = exerciseName) }
    }

    fun onMetricSelected(metric: ProgressMetric) {
        chart.update { it.copy(metric = metric) }
    }

    fun onPreviousMonth() {
        val shown = uiState.value.calendar
        if (shown.canGoPrevious) calendar.value = shown.selection.moveMonth(-1, today)
    }

    fun onNextMonth() {
        val shown = uiState.value.calendar
        if (shown.canGoNext) calendar.value = shown.selection.moveMonth(1, today)
    }

    fun onDayClick(dayOfMonth: Int) {
        calendar.value = uiState.value.calendar.selection.selectDay(dayOfMonth)
    }

    fun onDeleteWorkout(workoutId: Long) {
        viewModelScope.launch { repository.deleteWorkout(workoutId) }
    }

    private fun buildState(
        days: List<WorkoutDay>,
        workouts: List<CompletedWorkout>,
        chart: ChartSelection,
        calendar: CalendarSelection,
    ) = HomeUiState(
        days = days.map { it.toSummary() },
        progress = ProgressStateBuilder.build(workouts, chart.exercise, chart.metric),
        calendar = CalendarStateBuilder.build(workouts, calendar, today),
    )
}
