package com.lukeneedham.gym.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.workout_collapse
import com.lukeneedham.gym.generated.resources.workout_done_title
import com.lukeneedham.gym.generated.resources.workout_empty
import com.lukeneedham.gym.generated.resources.workout_expand
import com.lukeneedham.gym.generated.resources.workout_hide_exercises
import com.lukeneedham.gym.generated.resources.workout_exercise_progress
import com.lukeneedham.gym.generated.resources.workout_peek_finished_subtitle
import com.lukeneedham.gym.generated.resources.workout_peek_start_subtitle
import com.lukeneedham.gym.generated.resources.workout_peek_start_title
import com.lukeneedham.gym.generated.resources.workout_show_exercises
import com.lukeneedham.gym.ui.components.AppIcon
import com.lukeneedham.gym.ui.components.AppIconButton
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.toColor
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The tab of the workout sheet that always shows at the bottom: what is in progress, or an invitation to start. Stateless and
 * unaware of the sheet around it, which makes it clickable.
 */
@Composable
internal fun WorkoutPeek(
    state: WorkoutSheetUiState,
    isExpanded: Boolean,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.current.colors
    val title: String
    val subtitle: String
    when (state) {
        is WorkoutSheetUiState.Active -> {
            title = state.dayName
            subtitle = stringResource(Res.string.workout_exercise_progress, state.exerciseNumber, state.exerciseCount)
        }
        is WorkoutSheetUiState.Empty -> {
            title = state.dayName
            subtitle = stringResource(Res.string.workout_empty)
        }
        is WorkoutSheetUiState.Finished -> {
            title = stringResource(Res.string.workout_done_title)
            subtitle = stringResource(Res.string.workout_peek_finished_subtitle, state.setsSaved)
        }
        WorkoutSheetUiState.Loading, is WorkoutSheetUiState.Idle -> {
            title = stringResource(Res.string.workout_peek_start_title)
            subtitle = stringResource(Res.string.workout_peek_start_subtitle)
        }
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state is WorkoutSheetUiState.Active) {
            // The menu icon opens the list of the exercises of the day (a click of its own, apart from the one of the tab)
            val isListShown = state.isShowingExercises && isExpanded
            AppIconButton(
                icon = AppIcons.menu,
                contentDescription = stringResource(if (isListShown) Res.string.workout_hide_exercises else Res.string.workout_show_exercises),
                onClick = onMenuClick,
                tint = colors.day.text,
                background = state.color.toColor(colors.day),
            )
        } else {
            Box(
                modifier = Modifier.size(40.dp).background(colors.accent.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(icon = AppIcons.playArrow, contentDescription = null, tint = colors.accent.text)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            AppText(text = title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            AppText(text = subtitle, fontSize = 13.sp, color = colors.text.secondary)
        }
        AppIcon(
            icon = if (isExpanded) AppIcons.expandMore else AppIcons.expandLess,
            contentDescription = stringResource(if (isExpanded) Res.string.workout_collapse else Res.string.workout_expand),
        )
    }
}

@Composable
private fun PreviewPeek(state: WorkoutSheetUiState, isExpanded: Boolean = false) {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.sheet.background)) {
            WorkoutPeek(state = state, isExpanded = isExpanded, onMenuClick = {}, modifier = Modifier.padding(vertical = 16.dp))
        }
    }
}

@Preview
@Composable
private fun Preview() {
    PreviewPeek(WorkoutSheetUiState.Idle(days = emptyList()))
}

@Preview
@Composable
private fun PreviewActive() {
    PreviewPeek(
        WorkoutSheetUiState.Active(
            dayName = "Push day",
            color = DayColor.Red,
            exerciseName = "Bench press",
            exerciseNumber = 1,
            exerciseCount = 4,
            setNumber = 2,
            setCount = 3,
            targetReps = 8,
            nextExerciseName = null,
            repsInput = "8",
            weightInput = "60",
            setsDone = 1,
        ),
    )
}
