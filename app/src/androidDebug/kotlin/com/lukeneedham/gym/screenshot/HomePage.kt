package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.calendar.CalendarSelection
import com.lukeneedham.gym.ui.calendar.CalendarStateBuilder
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.home.HomePageContent
import com.lukeneedham.gym.ui.home.HomeUiState
import com.lukeneedham.gym.ui.progress.ProgressMetric
import com.lukeneedham.gym.ui.progress.ProgressState
import com.lukeneedham.gym.ui.theme.AppTheme
import kotlinx.datetime.LocalDate

/** Rendered by CI to docs/screenshots/<position in order.txt>-HomePage.png. */
@Preview
@Composable
private fun HomePageScreenshot() {
    val state = HomeUiState(
        days = listOf(
            DaySummary(id = 1, name = "Push", color = DayColor.Red, exerciseCount = 5),
            DaySummary(id = 2, name = "Pull", color = DayColor.Blue, exerciseCount = 4),
        ),
        progress = ProgressState(exercises = emptyList(), selectedExercise = null, metric = ProgressMetric.TopWeight, points = emptyList()),
        calendar = CalendarStateBuilder.build(
            workouts = emptyList(),
            selection = CalendarSelection.of(LocalDate(2026, 12, 16)),
            today = LocalDate(2026, 12, 16),
        ),
    )
    AppTheme {
        HomePageContent(
            state = state,
            onOpenSettings = {},
            onOpenWorkout = {},
            onNewWorkout = {},
            onExerciseSelected = {},
            onMetricSelected = {},
            onPreviousMonth = {},
            onNextMonth = {},
            onDayClick = {},
            onDeleteWorkout = {},
        )
    }
}
