package com.lukeneedham.gym.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.progress_empty
import com.lukeneedham.gym.generated.resources.progress_exercise_label
import com.lukeneedham.gym.generated.resources.progress_metric_reps
import com.lukeneedham.gym.generated.resources.progress_metric_weight
import com.lukeneedham.gym.generated.resources.progress_title
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppButtonStyle
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun ProgressPageContent(
    state: ProgressUiState,
    onBack: () -> Unit,
    onExerciseSelected: (String) -> Unit,
    onMetricSelected: (ProgressMetric) -> Unit,
) {
    PageContainer {
        PageHeader(title = stringResource(Res.string.progress_title), onBack = onBack)
        if (state.exercises.isEmpty()) {
            AppText(text = stringResource(Res.string.progress_empty), fontSize = 16.sp)
        } else {
            AppText(text = stringResource(Res.string.progress_exercise_label), fontSize = 13.sp)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.exercises.forEach { exercise ->
                    Chip(text = exercise, isSelected = exercise == state.selectedExercise, onClick = { onExerciseSelected(exercise) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(
                    text = stringResource(Res.string.progress_metric_weight),
                    isSelected = state.metric == ProgressMetric.TopWeight,
                    onClick = { onMetricSelected(ProgressMetric.TopWeight) },
                )
                Chip(
                    text = stringResource(Res.string.progress_metric_reps),
                    isSelected = state.metric == ProgressMetric.TotalReps,
                    onClick = { onMetricSelected(ProgressMetric.TotalReps) },
                )
            }
            LineChart(points = state.points, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Chip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .background(if (isSelected) colors.accent.background else colors.card, shape)
            .border(1.dp, if (isSelected) colors.accent.background else colors.border, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(text = text, fontSize = 15.sp, color = if (isSelected) colors.accent.text else colors.text.primary)
    }
}

@Preview
@Composable
private fun Preview() {
    val state = ProgressUiState(
        exercises = listOf("Bench press", "Overhead press", "Squat"),
        selectedExercise = "Bench press",
        metric = ProgressMetric.TopWeight,
        points = listOf(
            ProgressPoint(LocalDate(2026, 11, 3), 55.0),
            ProgressPoint(LocalDate(2026, 11, 10), 57.5),
            ProgressPoint(LocalDate(2026, 11, 17), 57.5),
            ProgressPoint(LocalDate(2026, 11, 24), 60.0),
            ProgressPoint(LocalDate(2026, 12, 1), 62.5),
        ),
    )
    AppTheme { ProgressPageContent(state, onBack = {}, onExerciseSelected = {}, onMetricSelected = {}) }
}
