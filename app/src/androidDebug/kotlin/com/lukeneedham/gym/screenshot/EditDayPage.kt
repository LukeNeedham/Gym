package com.lukeneedham.gym.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.editday.EditDayPageContent
import com.lukeneedham.gym.ui.editday.EditDayUiState
import com.lukeneedham.gym.ui.editday.ExerciseFormState
import com.lukeneedham.gym.ui.editday.ExerciseItem
import com.lukeneedham.gym.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-EditDayPage.png. */
@Preview
@Composable
private fun EditDayPageScreenshot() {
    val state = EditDayUiState(
        isLoaded = true,
        name = "Push day",
        color = DayColor.Red,
        exercises = listOf(
            ExerciseItem(id = 1, name = "Bench press", sets = 3, reps = 8, baselineWeight = 60.0),
            ExerciseItem(id = 2, name = "Overhead press", sets = 3, reps = 10, baselineWeight = 40.0),
            ExerciseItem(id = 3, name = "Push ups", sets = 3, reps = 15, baselineWeight = null),
        ),
        form = ExerciseFormState(
            editingId = 1,
            name = "Bench press",
            sets = "3",
            reps = "8",
            weight = "60",
            instructions = listOf("Bench at 30 degrees", "Elbows tucked, shoulder blades pinched"),
        ),
    )
    AppTheme {
        EditDayPageContent(
            state = state,
            onBack = {},
            onNameChange = {},
            onColorSelected = {},
            onFormNameChange = {},
            onFormSetsChange = {},
            onFormRepsChange = {},
            onFormWeightChange = {},
            onFormInstructionChange = { _, _ -> },
            onFormInstructionDelete = {},
            onFormNewInstructionChange = {},
            onFormAddInstruction = {},
            onSaveExercise = {},
            onEditExercise = {},
            onCancelEdit = {},
            onDeleteExercise = {},
            onDeleteDay = {},
        )
    }
}
