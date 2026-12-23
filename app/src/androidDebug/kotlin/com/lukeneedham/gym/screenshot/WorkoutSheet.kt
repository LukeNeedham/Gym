package com.lukeneedham.gym.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.workout.WorkoutPeek
import com.lukeneedham.gym.ui.workout.WorkoutSheetContent
import com.lukeneedham.gym.ui.workout.WorkoutSheetUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-WorkoutSheet.png. */
@Preview
@Composable
private fun WorkoutSheetScreenshot() {
    val state = WorkoutSheetUiState.Active(
        dayName = "Push day",
        color = DayColor.Red,
        exerciseName = "Bench press",
        exerciseNumber = 1,
        exerciseCount = 5,
        setNumber = 2,
        setCount = 3,
        targetReps = 8,
        nextExerciseName = "Overhead press",
        repsInput = "8",
        weightInput = "62.5",
        setsDone = 1,
        instructions = listOf("Bench at 30 degrees", "Elbows tucked, shoulder blades pinched"),
    )
    AppTheme {
        Column(Modifier.background(AppTheme.current.colors.sheet.background)) {
            WorkoutPeek(state = state, isExpanded = true, onMenuClick = {})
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
