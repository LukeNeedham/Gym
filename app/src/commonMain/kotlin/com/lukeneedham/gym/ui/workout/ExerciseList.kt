package com.lukeneedham.gym.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.workout_exercise_status_current
import com.lukeneedham.gym.generated.resources.workout_exercise_status_done
import com.lukeneedham.gym.generated.resources.workout_exercise_status_not_started
import com.lukeneedham.gym.generated.resources.workout_exercises_title
import com.lukeneedham.gym.ui.components.AppIcon
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Every exercise of the day, with a tick when it is done, an icon for the one in progress and another for those not started.
 * Tapping one jumps to it. Stateless: the index is the position in [exercises].
 */
@Composable
internal fun ExerciseList(
    exercises: List<ExerciseListItem>,
    onExerciseClick: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppText(text = stringResource(Res.string.workout_exercises_title), fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        exercises.forEachIndexed { index, exercise ->
            ExerciseRow(exercise = exercise, onClick = { onExerciseClick(index) })
        }
    }
}

@Composable
private fun ExerciseRow(exercise: ExerciseListItem, onClick: () -> Unit) {
    val colors = AppTheme.current.colors
    val isCurrent = exercise.status == ExerciseListItem.Status.Current
    val icon = when (exercise.status) {
        ExerciseListItem.Status.Done -> AppIcons.check
        ExerciseListItem.Status.Current -> AppIcons.playArrow
        ExerciseListItem.Status.NotStarted -> AppIcons.notStarted
    }
    val description = stringResource(
        when (exercise.status) {
            ExerciseListItem.Status.Done -> Res.string.workout_exercise_status_done
            ExerciseListItem.Status.Current -> Res.string.workout_exercise_status_current
            ExerciseListItem.Status.NotStarted -> Res.string.workout_exercise_status_not_started
        },
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCurrent) colors.accent.container else colors.card)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(
            icon = icon,
            contentDescription = description,
            tint = when (exercise.status) {
                ExerciseListItem.Status.Done -> colors.accent.background
                ExerciseListItem.Status.Current -> colors.accent.containerText
                ExerciseListItem.Status.NotStarted -> colors.text.secondary
            },
        )
        AppText(
            text = exercise.name,
            fontSize = 16.sp,
            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isCurrent) colors.accent.containerText else colors.text.primary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.sheet.background).padding(16.dp)) {
            ExerciseList(
                exercises = listOf(
                    ExerciseListItem("Bench press", ExerciseListItem.Status.Done),
                    ExerciseListItem("Cable flies", ExerciseListItem.Status.NotStarted),
                    ExerciseListItem("Overhead press", ExerciseListItem.Status.Current),
                    ExerciseListItem("Triceps pushdown", ExerciseListItem.Status.NotStarted),
                ),
                onExerciseClick = {},
            )
        }
    }
}
