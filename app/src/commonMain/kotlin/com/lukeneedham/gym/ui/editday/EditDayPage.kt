package com.lukeneedham.gym.ui.editday

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun EditDayPage(dayId: Long, onBack: () -> Unit) {
    val viewModel = koinViewModel<EditDayViewModel>(parameters = { parametersOf(dayId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.closeEvents.collect { onBack() }
    }
    EditDayPageContent(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onColorSelected = viewModel::onColorSelected,
        onFormNameChange = viewModel::onFormNameChange,
        onFormSetsChange = viewModel::onFormSetsChange,
        onFormRepsChange = viewModel::onFormRepsChange,
        onFormWeightChange = viewModel::onFormWeightChange,
        onFormInstructionChange = viewModel::onFormInstructionChange,
        onFormInstructionDelete = viewModel::onFormInstructionDelete,
        onFormNewInstructionChange = viewModel::onFormNewInstructionChange,
        onFormAddInstruction = viewModel::onFormAddInstruction,
        onSaveExercise = viewModel::onSaveExercise,
        onEditExercise = viewModel::onEditExercise,
        onCancelEdit = viewModel::onCancelEdit,
        onDeleteExercise = viewModel::onDeleteExercise,
        onDeleteDay = viewModel::onDeleteDay,
    )
}
