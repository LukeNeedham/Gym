package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.theme.AppTheme
import com.lukeneedham.gym.ui.workout.WorkoutPageContent
import com.lukeneedham.gym.ui.workout.WorkoutUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-WorkoutPage.png. */
@Preview
@Composable
private fun WorkoutPageScreenshot() {
    val state = WorkoutUiState.Active(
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
        WorkoutPageContent(state, onBack = {}, onRepsChange = {}, onWeightChange = {}, onInstructionChange = { _, _ -> }, onInstructionDelete = {}, onNewInstructionChange = {}, onAddInstruction = {}, onSaveSet = {}, onSkipExercise = {}, onFinishEarly = {})
    }
}
