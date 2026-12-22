package com.lukeneedham.gym.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.workout_done_button
import com.lukeneedham.gym.generated.resources.workout_done_summary
import com.lukeneedham.gym.generated.resources.workout_done_title
import com.lukeneedham.gym.generated.resources.workout_empty
import com.lukeneedham.gym.generated.resources.workout_exercise_progress
import com.lukeneedham.gym.generated.resources.workout_finish_early
import com.lukeneedham.gym.generated.resources.workout_last_exercise
import com.lukeneedham.gym.generated.resources.workout_reps_label
import com.lukeneedham.gym.generated.resources.workout_save_set
import com.lukeneedham.gym.generated.resources.workout_saving
import com.lukeneedham.gym.generated.resources.workout_set_progress
import com.lukeneedham.gym.generated.resources.workout_skip_exercise
import com.lukeneedham.gym.generated.resources.workout_target
import com.lukeneedham.gym.generated.resources.workout_up_next
import com.lukeneedham.gym.generated.resources.workout_weight_label
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppButtonStyle
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.AppTextField
import com.lukeneedham.gym.ui.components.InstructionsEditor
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.toColor
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun WorkoutPageContent(
    state: WorkoutUiState,
    onBack: () -> Unit,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onInstructionChange: (index: Int, text: String) -> Unit,
    onInstructionDelete: (index: Int) -> Unit,
    onNewInstructionChange: (String) -> Unit,
    onAddInstruction: () -> Unit,
    onSaveSet: () -> Unit,
    onSkipExercise: () -> Unit,
    onFinishEarly: () -> Unit,
) {
    PageContainer {
        when (state) {
            WorkoutUiState.Loading -> AppText(text = stringResource(Res.string.workout_saving), fontSize = 18.sp)

            is WorkoutUiState.Empty -> {
                PageHeader(title = state.dayName, onBack = onBack)
                AppText(text = stringResource(Res.string.workout_empty), fontSize = 16.sp)
            }

            is WorkoutUiState.Active -> ActiveWorkout(
                state = state,
                onRepsChange = onRepsChange,
                onWeightChange = onWeightChange,
                onInstructionChange = onInstructionChange,
                onInstructionDelete = onInstructionDelete,
                onNewInstructionChange = onNewInstructionChange,
                onAddInstruction = onAddInstruction,
                onSaveSet = onSaveSet,
                onSkipExercise = onSkipExercise,
                onFinishEarly = onFinishEarly,
            )

            is WorkoutUiState.Finished -> {
                AppText(
                    text = stringResource(Res.string.workout_done_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                AppText(text = state.dayName, fontSize = 18.sp)
                AppText(text = stringResource(Res.string.workout_done_summary, state.setsSaved), fontSize = 16.sp)
                AppButton(
                    text = stringResource(Res.string.workout_done_button),
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkout(
    state: WorkoutUiState.Active,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onInstructionChange: (index: Int, text: String) -> Unit,
    onInstructionDelete: (index: Int) -> Unit,
    onNewInstructionChange: (String) -> Unit,
    onAddInstruction: () -> Unit,
    onSaveSet: () -> Unit,
    onSkipExercise: () -> Unit,
    onFinishEarly: () -> Unit,
) {
    val colors = AppTheme.current.colors
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(14.dp).background(state.color.toColor(colors.day), CircleShape))
        AppText(text = state.dayName, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
    AppText(
        text = stringResource(Res.string.workout_exercise_progress, state.exerciseNumber, state.exerciseCount),
        fontSize = 14.sp,
    )
    AppText(text = state.exerciseName, fontSize = 32.sp, fontWeight = FontWeight.Bold)
    AppText(
        text = stringResource(Res.string.workout_set_progress, state.setNumber, state.setCount),
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
    )
    AppText(text = stringResource(Res.string.workout_target, state.targetReps), fontSize = 16.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppTextField(
            value = state.repsInput,
            onValueChange = onRepsChange,
            label = stringResource(Res.string.workout_reps_label),
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
        )
        AppTextField(
            value = state.weightInput,
            onValueChange = onWeightChange,
            label = stringResource(Res.string.workout_weight_label),
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Decimal,
        )
    }
    AppButton(
        text = stringResource(Res.string.workout_save_set),
        onClick = onSaveSet,
        enabled = state.canSaveSet,
        modifier = Modifier.fillMaxWidth(),
    )
    InstructionsEditor(
        instructions = state.instructions,
        newInstruction = state.newInstruction,
        onInstructionChange = onInstructionChange,
        onInstructionDelete = onInstructionDelete,
        onNewInstructionChange = onNewInstructionChange,
        onAddInstruction = onAddInstruction,
    )
    AppText(
        text = state.nextExerciseName?.let { stringResource(Res.string.workout_up_next, it) }
            ?: stringResource(Res.string.workout_last_exercise),
        fontSize = 14.sp,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppButton(
            text = stringResource(Res.string.workout_skip_exercise),
            onClick = onSkipExercise,
            modifier = Modifier.fillMaxWidth(),
            style = AppButtonStyle.Secondary,
        )
        // Only once something was done: finishing a workout with nothing in it would save nothing
        if (state.setsDone > 0) {
            AppButton(
                text = stringResource(Res.string.workout_finish_early),
                onClick = onFinishEarly,
                modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Secondary,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val state = WorkoutUiState.Active(
        dayName = "Push day",
        color = DayColor.Red,
        exerciseName = "Bench press",
        exerciseNumber = 1,
        exerciseCount = 4,
        setNumber = 2,
        setCount = 3,
        targetReps = 8,
        nextExerciseName = "Overhead press",
        repsInput = "8",
        weightInput = "62.5",
        setsDone = 1,
        instructions = listOf("Bench at 30 degrees", "Elbows tucked"),
    )
    AppTheme {
        WorkoutPageContent(state, onBack = {}, onRepsChange = {}, onWeightChange = {}, onInstructionChange = { _, _ -> }, onInstructionDelete = {}, onNewInstructionChange = {}, onAddInstruction = {}, onSaveSet = {}, onSkipExercise = {}, onFinishEarly = {})
    }
}

@Preview
@Composable
private fun PreviewFinished() {
    AppTheme {
        WorkoutPageContent(
            state = WorkoutUiState.Finished(dayName = "Push day", setsSaved = 12),
            onBack = {},
            onRepsChange = {},
            onWeightChange = {},
            onInstructionChange = { _, _ -> },
            onInstructionDelete = {},
            onNewInstructionChange = {},
            onAddInstruction = {},
            onSaveSet = {},
            onSkipExercise = {},
            onFinishEarly = {},
        )
    }
}
