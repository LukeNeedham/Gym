package com.lukeneedham.gym.ui.progress

import kotlinx.datetime.LocalDate

data class ProgressUiState(
    /** The exercises that were done at least once. */
    val exercises: List<String>,
    val selectedExercise: String?,
    val metric: ProgressMetric,
    /** One point for each workout that has the selected exercise, the oldest first. */
    val points: List<ProgressPoint>,
)

data class ProgressPoint(
    val date: LocalDate,
    val value: Double,
)
