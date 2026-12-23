package com.lukeneedham.gym.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.common.debug.scale
import com.lukeneedham.common.ui.LocalAnimationSpeed
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.cancel
import com.lukeneedham.gym.generated.resources.workout_discard
import com.lukeneedham.gym.generated.resources.workout_discard_confirm
import com.lukeneedham.gym.generated.resources.workout_discard_text
import com.lukeneedham.gym.generated.resources.workout_discard_title
import com.lukeneedham.gym.generated.resources.workout_done_button
import com.lukeneedham.gym.generated.resources.workout_done_summary
import com.lukeneedham.gym.generated.resources.workout_done_title
import com.lukeneedham.gym.generated.resources.workout_empty
import com.lukeneedham.gym.generated.resources.workout_exercise_progress
import com.lukeneedham.gym.generated.resources.workout_finish_early
import com.lukeneedham.gym.generated.resources.workout_last_exercise
import com.lukeneedham.gym.generated.resources.workout_pick_another_day
import com.lukeneedham.gym.generated.resources.workout_pick_empty
import com.lukeneedham.gym.generated.resources.workout_pick_title
import com.lukeneedham.gym.generated.resources.workout_reps_unit
import com.lukeneedham.gym.generated.resources.workout_save_set
import com.lukeneedham.gym.generated.resources.workout_skip_exercise
import com.lukeneedham.gym.generated.resources.workout_up_next
import com.lukeneedham.gym.generated.resources.workout_weight_unit
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppButtonStyle
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.DayCard
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.components.InstructionsEditor
import com.lukeneedham.gym.ui.components.InstructionsView
import com.lukeneedham.gym.ui.components.UnitTextField
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.theme.WorkoutColorTheme
import com.lukeneedham.gym.ui.theme.toColor
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** A short rest after the last dot has filled, to see it. */
private const val dotsPauseMillis = 150L

/**
 * What the workout sheet shows when it is open. Stateless and unaware of the sheet around it. `internal`: the screenshots use it too.
 * The instructions are read here, and only edited in their own [InstructionsEditor], which opens from the edit icon.
 */
@Composable
internal fun WorkoutSheetContent(
    state: WorkoutSheetUiState,
    onStartDay: (dayId: Long) -> Unit,
    onPickAnotherDay: () -> Unit,
    onFinishedDone: () -> Unit,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onEditInstructions: () -> Unit,
    onDoneEditingInstructions: () -> Unit,
    onInstructionChange: (index: Int, text: String) -> Unit,
    onInstructionDelete: (index: Int) -> Unit,
    onNewInstructionChange: (String) -> Unit,
    onAddInstruction: () -> Unit,
    onSaveSet: () -> Unit,
    onSkipExercise: () -> Unit,
    onFinishEarly: () -> Unit,
    onDiscard: () -> Unit,
    onDiscardCancel: () -> Unit,
    onDiscardConfirm: () -> Unit,
    onSetDotsAnimated: () -> Unit,
    onExerciseClick: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    WorkoutColorTheme(state.workoutColor) {
        Column(modifier = modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (state) {
                WorkoutSheetUiState.Loading -> Unit

                is WorkoutSheetUiState.Idle -> PickDay(days = state.days, onStartDay = onStartDay)

                is WorkoutSheetUiState.Empty -> {
                    AppText(text = state.dayName, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    AppText(
                        text = stringResource(Res.string.workout_empty),
                        fontSize = 16.sp,
                        color = AppTheme.current.colors.text.secondary,
                    )
                    AppButton(
                        text = stringResource(Res.string.workout_pick_another_day),
                        onClick = onPickAnotherDay,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is WorkoutSheetUiState.Active -> if (state.isShowingExercises) {
                    ExerciseList(exercises = state.exercises, onExerciseClick = onExerciseClick)
                } else ActiveWorkout(
                    state = state,
                    onRepsChange = onRepsChange,
                    onWeightChange = onWeightChange,
                    onEditInstructions = onEditInstructions,
                    onDoneEditingInstructions = onDoneEditingInstructions,
                    onInstructionChange = onInstructionChange,
                    onInstructionDelete = onInstructionDelete,
                    onNewInstructionChange = onNewInstructionChange,
                    onAddInstruction = onAddInstruction,
                    onSaveSet = onSaveSet,
                    onSkipExercise = onSkipExercise,
                    onFinishEarly = onFinishEarly,
                    onDiscard = onDiscard,
                    onDiscardCancel = onDiscardCancel,
                    onDiscardConfirm = onDiscardConfirm,
                    onSetDotsAnimated = onSetDotsAnimated,
                )

                is WorkoutSheetUiState.Finished -> {
                    AppText(text = stringResource(Res.string.workout_done_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    AppText(text = state.dayName, fontSize = 18.sp)
                    AppText(
                        text = stringResource(Res.string.workout_done_summary, state.setsSaved),
                        fontSize = 16.sp,
                        color = AppTheme.current.colors.text.secondary,
                    )
                    AppButton(
                        text = stringResource(Res.string.workout_done_button),
                        onClick = onFinishedDone,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** No workout is in progress: the days to start one from. */
@Composable
private fun PickDay(days: List<DaySummary>, onStartDay: (dayId: Long) -> Unit) {
    AppText(text = stringResource(Res.string.workout_pick_title), fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
    if (days.isEmpty()) {
        AppText(
            text = stringResource(Res.string.workout_pick_empty),
            fontSize = 16.sp,
            color = AppTheme.current.colors.text.secondary,
        )
    }
    days.forEach { day -> DayCard(day = day, onClick = { onStartDay(day.id) }) }
}

@Composable
private fun ActiveWorkout(
    state: WorkoutSheetUiState.Active,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onEditInstructions: () -> Unit,
    onDoneEditingInstructions: () -> Unit,
    onInstructionChange: (index: Int, text: String) -> Unit,
    onInstructionDelete: (index: Int) -> Unit,
    onNewInstructionChange: (String) -> Unit,
    onAddInstruction: () -> Unit,
    onSaveSet: () -> Unit,
    onSkipExercise: () -> Unit,
    onFinishEarly: () -> Unit,
    onDiscard: () -> Unit,
    onDiscardCancel: () -> Unit,
    onDiscardConfirm: () -> Unit,
    onSetDotsAnimated: () -> Unit,
) {
    val colors = AppTheme.current.colors
    // The last dot of an exercise gets the time to finish before the next exercise slides in (the speed setting scales the time)
    val dotsDuration = LocalAnimationSpeed.current.scale(dotAnimationMillis)
    LaunchedEffect(state.isCompleting) {
        if (state.isCompleting) {
            delay(dotsDuration + dotsPauseMillis)
            onSetDotsAnimated()
        }
    }
    ExerciseHeader(
        exerciseName = state.exerciseName,
        workoutExerciseNames = state.exercises.map { it.name },
        exerciseNumber = state.exerciseNumber,
        setNumber = if (state.isCompleting) state.setCount + 1 else state.setNumber,
        setCount = state.setCount,
        color = state.color.toColor(colors.day),
    )

    // The set that is being done, in its own card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, RoundedCornerShape(24.dp))
            .padding(16.dp),
    ) {
        // One line: the boxes have a fixed width, and what is left is split evenly between the two gaps
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            UnitTextField(
                value = state.repsInput,
                onValueChange = onRepsChange,
                unit = stringResource(Res.string.workout_reps_unit),
                keyboardType = KeyboardType.Number,
            )
            Spacer(Modifier.weight(1f))
            UnitTextField(
                value = state.weightInput,
                onValueChange = onWeightChange,
                unit = stringResource(Res.string.workout_weight_unit),
                keyboardType = KeyboardType.Decimal,
            )
            Spacer(Modifier.weight(1f))
            SaveSetButton(enabled = state.canSaveSet, onClick = onSaveSet)
        }
    }

    // By default the instructions are only read: the editor is its own component, and opens from the edit icon
    if (state.isEditingInstructions) {
        InstructionsEditor(
            instructions = state.instructions,
            newInstruction = state.newInstruction,
            onInstructionChange = onInstructionChange,
            onInstructionDelete = onInstructionDelete,
            onNewInstructionChange = onNewInstructionChange,
            onAddInstruction = onAddInstruction,
            onDone = onDoneEditingInstructions,
        )
    } else {
        InstructionsView(instructions = state.instructions, onEdit = onEditInstructions)
    }

    AppText(
        text = state.nextExerciseName?.let { stringResource(Res.string.workout_up_next, it) }
            ?: stringResource(Res.string.workout_last_exercise),
        fontSize = 14.sp,
        color = colors.text.secondary,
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
        if (state.isConfirmingDiscard) {
            DiscardConfirmation(onCancel = onDiscardCancel, onConfirm = onDiscardConfirm)
        } else {
            AppButton(
                text = stringResource(Res.string.workout_discard),
                onClick = onDiscard,
                modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Danger,
            )
        }
    }
}

/** The bicep that saves the set, faded while the set cannot be saved. */
@Composable
private fun SaveSetButton(enabled: Boolean, onClick: () -> Unit) {
    val description = stringResource(Res.string.workout_save_set)
    Box(
        modifier = Modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(AppTheme.current.colors.accent.background)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        AppText(text = "\uD83D\uDCAA", fontSize = 22.sp, modifier = Modifier.clearAndSetSemantics {})
    }
}

@Composable
private fun DiscardConfirmation(onCancel: () -> Unit, onConfirm: () -> Unit) {
    val colors = AppTheme.current.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppText(text = stringResource(Res.string.workout_discard_title), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        AppText(text = stringResource(Res.string.workout_discard_text), fontSize = 14.sp, color = colors.text.secondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                text = stringResource(Res.string.cancel),
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Secondary,
            )
            AppButton(
                text = stringResource(Res.string.workout_discard_confirm),
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                style = AppButtonStyle.Danger,
            )
        }
    }
}

private val previewActive = WorkoutSheetUiState.Active(
    dayName = "Push",
    color = DayColor.Red,
    exerciseName = "Bench press",
    exerciseNumber = 1,
    exerciseCount = 4,
    setNumber = 2,
    setCount = 3,
    nextExerciseName = "Overhead press",
    repsInput = "8",
    weightInput = "62.5",
    setsDone = 1,
    progressSets = 1,
    totalSets = 12,
    instructions = listOf("Bench at 30 degrees", "Elbows tucked"),
)

@Composable
private fun PreviewContent(state: WorkoutSheetUiState) {
    AppTheme {
        WorkoutColorTheme(state.workoutColor) {
            Box(Modifier.background(AppTheme.current.colors.sheet.background)) {
                WorkoutSheetContent(
                    state = state,
                    onStartDay = {},
                    onPickAnotherDay = {},
                    onFinishedDone = {},
                    onRepsChange = {},
                    onWeightChange = {},
                    onEditInstructions = {},
                    onDoneEditingInstructions = {},
                    onInstructionChange = { _, _ -> },
                    onInstructionDelete = {},
                    onNewInstructionChange = {},
                    onAddInstruction = {},
                    onSaveSet = {},
                    onSkipExercise = {},
                    onFinishEarly = {},
                    onDiscard = {},
                    onDiscardCancel = {},
                    onDiscardConfirm = {},
                    onSetDotsAnimated = {},
                    onExerciseClick = {},
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    PreviewContent(previewActive)
}

@Preview
@Composable
private fun PreviewExercises() {
    PreviewContent(
        previewActive.copy(
            isShowingExercises = true,
            exercises = listOf(
                ExerciseListItem("Bench press", ExerciseListItem.Status.Done),
                ExerciseListItem("Cable flies", ExerciseListItem.Status.NotStarted),
                ExerciseListItem("Overhead press", ExerciseListItem.Status.Current),
            ),
        ),
    )
}

@Preview
@Composable
private fun PreviewEditingInstructions() {
    PreviewContent(previewActive.copy(isEditingInstructions = true))
}

@Preview
@Composable
private fun PreviewIdle() {
    PreviewContent(
        WorkoutSheetUiState.Idle(
            days = listOf(
                DaySummary(id = 1, name = "Push", color = DayColor.Red, exerciseCount = 5),
                DaySummary(id = 2, name = "Pull", color = DayColor.Blue, exerciseCount = 4),
            ),
        ),
    )
}

@Preview
@Composable
private fun PreviewFinished() {
    PreviewContent(WorkoutSheetUiState.Finished(dayName = "Push", setsSaved = 12, workoutColor = DayColor.Red))
}
