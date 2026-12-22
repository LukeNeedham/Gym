package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.ui.progress.ProgressMetric
import com.lukeneedham.gym.ui.progress.ProgressPageContent
import com.lukeneedham.gym.ui.progress.ProgressPoint
import com.lukeneedham.gym.ui.progress.ProgressUiState
import com.lukeneedham.gym.ui.theme.AppTheme
import kotlinx.datetime.LocalDate

/** Rendered by CI to docs/screenshots/<position in order.txt>-ProgressPage.png. */
@Preview
@Composable
private fun ProgressPageScreenshot() {
    val state = ProgressUiState(
        exercises = listOf("Bench press", "Overhead press", "Squat"),
        selectedExercise = "Bench press",
        metric = ProgressMetric.TopWeight,
        points = listOf(
            ProgressPoint(LocalDate(2026, 10, 27), 50.0),
            ProgressPoint(LocalDate(2026, 11, 3), 52.5),
            ProgressPoint(LocalDate(2026, 11, 10), 55.0),
            ProgressPoint(LocalDate(2026, 11, 17), 55.0),
            ProgressPoint(LocalDate(2026, 11, 24), 57.5),
            ProgressPoint(LocalDate(2026, 12, 1), 60.0),
            ProgressPoint(LocalDate(2026, 12, 8), 62.5),
        ),
    )
    AppTheme { ProgressPageContent(state, onBack = {}, onExerciseSelected = {}, onMetricSelected = {}) }
}
