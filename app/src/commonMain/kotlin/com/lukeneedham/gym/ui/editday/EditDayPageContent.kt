package com.lukeneedham.gym.ui.editday

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.cancel
import com.lukeneedham.gym.generated.resources.delete
import com.lukeneedham.gym.generated.resources.edit
import com.lukeneedham.gym.generated.resources.edit_day_color
import com.lukeneedham.gym.generated.resources.edit_day_delete
import com.lukeneedham.gym.generated.resources.edit_day_exercises
import com.lukeneedham.gym.generated.resources.edit_day_name_first
import com.lukeneedham.gym.generated.resources.edit_day_name_label
import com.lukeneedham.gym.generated.resources.edit_day_new_title
import com.lukeneedham.gym.generated.resources.edit_day_no_exercises
import com.lukeneedham.gym.generated.resources.edit_day_title
import com.lukeneedham.gym.generated.resources.exercise_form_add
import com.lukeneedham.gym.generated.resources.exercise_form_add_title
import com.lukeneedham.gym.generated.resources.exercise_form_edit_title
import com.lukeneedham.gym.generated.resources.exercise_form_name
import com.lukeneedham.gym.generated.resources.exercise_form_reps
import com.lukeneedham.gym.generated.resources.exercise_form_save
import com.lukeneedham.gym.generated.resources.exercise_form_sets
import com.lukeneedham.gym.generated.resources.exercise_form_weight
import com.lukeneedham.gym.generated.resources.exercise_summary
import com.lukeneedham.gym.generated.resources.exercise_summary_weight
import com.lukeneedham.gym.ui.components.AppButton
import com.lukeneedham.gym.ui.components.AppButtonStyle
import com.lukeneedham.gym.ui.components.AppIconButton
import com.lukeneedham.gym.ui.components.AppIcons
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.components.AppTextField
import com.lukeneedham.gym.ui.components.InstructionsEditor
import com.lukeneedham.gym.ui.components.PageContainer
import com.lukeneedham.gym.ui.components.PageHeader
import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun EditDayPageContent(
    state: EditDayUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onColorSelected: (DayColor) -> Unit,
    onFormNameChange: (String) -> Unit,
    onFormSetsChange: (String) -> Unit,
    onFormRepsChange: (String) -> Unit,
    onFormWeightChange: (String) -> Unit,
    onFormInstructionChange: (index: Int, text: String) -> Unit,
    onFormInstructionDelete: (index: Int) -> Unit,
    onFormNewInstructionChange: (String) -> Unit,
    onFormAddInstruction: () -> Unit,
    onSaveExercise: () -> Unit,
    onEditExercise: (exerciseId: Long) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteExercise: (exerciseId: Long) -> Unit,
    onDeleteDay: () -> Unit,
) {
    PageContainer {
        val title = if (state.isNew) Res.string.edit_day_new_title else Res.string.edit_day_title
        PageHeader(title = stringResource(title), onBack = onBack)
        // Not shown before the day is read: the field would be empty, and a typed name would be overwritten
        if (state.isLoaded) {
            AppTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(Res.string.edit_day_name_label),
                modifier = Modifier.fillMaxWidth(),
            )
            AppText(text = stringResource(Res.string.edit_day_color), fontSize = 13.sp)
            ColorPicker(selected = state.color, onSelected = onColorSelected)
            if (!state.isSaved) {
                AppText(text = stringResource(Res.string.edit_day_name_first), fontSize = 16.sp)
            } else {
                AppText(
                    text = stringResource(Res.string.edit_day_exercises),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (state.exercises.isEmpty()) {
                    AppText(text = stringResource(Res.string.edit_day_no_exercises), fontSize = 16.sp)
                }
                state.exercises.forEach { exercise ->
                    ExerciseRow(
                        exercise = exercise,
                        onEdit = { onEditExercise(exercise.id) },
                        onDelete = { onDeleteExercise(exercise.id) },
                    )
                }
                ExerciseForm(
                    form = state.form,
                    onNameChange = onFormNameChange,
                    onSetsChange = onFormSetsChange,
                    onRepsChange = onFormRepsChange,
                    onWeightChange = onFormWeightChange,
                    onInstructionChange = onFormInstructionChange,
                    onInstructionDelete = onFormInstructionDelete,
                    onNewInstructionChange = onFormNewInstructionChange,
                    onAddInstruction = onFormAddInstruction,
                    onSave = onSaveExercise,
                    onCancel = onCancelEdit,
                )
                AppButton(
                    text = stringResource(Res.string.edit_day_delete),
                    onClick = onDeleteDay,
                    modifier = Modifier.fillMaxWidth(),
                    style = AppButtonStyle.Danger,
                )
            }
        }
    }
}

@Composable
private fun ExerciseRow(exercise: ExerciseItem, onEdit: () -> Unit, onDelete: () -> Unit) {
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(12.dp)
    val summary = if (exercise.baselineWeight == null) {
        stringResource(Res.string.exercise_summary, exercise.sets, exercise.reps)
    } else {
        stringResource(Res.string.exercise_summary_weight, exercise.sets, exercise.reps, formatWeight(exercise.baselineWeight))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, shape)
            .border(1.dp, colors.border, shape)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AppText(text = exercise.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            AppText(text = summary, fontSize = 14.sp)
        }
        AppIconButton(
            icon = AppIcons.edit,
            contentDescription = stringResource(Res.string.edit),
            onClick = onEdit,
        )
        AppIconButton(
            icon = AppIcons.delete,
            contentDescription = stringResource(Res.string.delete),
            onClick = onDelete,
            tint = colors.status.failed,
        )
    }
}

@Composable
private fun ExerciseForm(
    form: ExerciseFormState,
    onNameChange: (String) -> Unit,
    onSetsChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onInstructionChange: (index: Int, text: String) -> Unit,
    onInstructionDelete: (index: Int) -> Unit,
    onNewInstructionChange: (String) -> Unit,
    onAddInstruction: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val isEditing = form.editingId != null
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppText(
            text = stringResource(if (isEditing) Res.string.exercise_form_edit_title else Res.string.exercise_form_add_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        AppTextField(
            value = form.name,
            onValueChange = onNameChange,
            label = stringResource(Res.string.exercise_form_name),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                value = form.sets,
                onValueChange = onSetsChange,
                label = stringResource(Res.string.exercise_form_sets),
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number,
            )
            AppTextField(
                value = form.reps,
                onValueChange = onRepsChange,
                label = stringResource(Res.string.exercise_form_reps),
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number,
            )
        }
        AppTextField(
            value = form.weight,
            onValueChange = onWeightChange,
            label = stringResource(Res.string.exercise_form_weight),
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Decimal,
        )
        InstructionsEditor(
            instructions = form.instructions,
            newInstruction = form.newInstruction,
            onInstructionChange = onInstructionChange,
            onInstructionDelete = onInstructionDelete,
            onNewInstructionChange = onNewInstructionChange,
            onAddInstruction = onAddInstruction,
        )
        AppButton(
            text = stringResource(if (isEditing) Res.string.exercise_form_save else Res.string.exercise_form_add),
            onClick = onSave,
            enabled = form.canSave,
            modifier = Modifier.fillMaxWidth(),
        )
        if (isEditing) {
            AppButton(
                text = stringResource(Res.string.cancel),
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Secondary,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val state = EditDayUiState(
        isLoaded = true,
        name = "Push",
        color = DayColor.Red,
        exercises = listOf(
            ExerciseItem(id = 1, name = "Bench press", sets = 3, reps = 8, baselineWeight = 60.0),
            ExerciseItem(id = 2, name = "Push ups", sets = 3, reps = 15, baselineWeight = null),
        ),
        form = ExerciseFormState.empty,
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
