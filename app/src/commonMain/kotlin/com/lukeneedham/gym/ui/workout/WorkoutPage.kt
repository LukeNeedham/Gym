package com.lukeneedham.gym.ui.workout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun WorkoutPage(dayId: Long, onBack: () -> Unit) {
    val viewModel = koinViewModel<WorkoutViewModel>(parameters = { parametersOf(dayId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    WorkoutPageContent(
        state = state,
        onBack = onBack,
        onRepsChange = viewModel::onRepsChange,
        onWeightChange = viewModel::onWeightChange,
        onInstructionChange = viewModel::onInstructionChange,
        onInstructionDelete = viewModel::onInstructionDelete,
        onNewInstructionChange = viewModel::onNewInstructionChange,
        onAddInstruction = viewModel::onAddInstruction,
        onSaveSet = viewModel::onSaveSet,
        onSkipExercise = viewModel::onSkipExercise,
        onFinishEarly = viewModel::onFinishEarly,
    )
}
