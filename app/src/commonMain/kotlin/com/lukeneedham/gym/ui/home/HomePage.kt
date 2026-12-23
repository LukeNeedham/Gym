package com.lukeneedham.gym.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun HomePage(
    onOpenSettings: () -> Unit,
    onOpenWorkout: (dayId: Long) -> Unit,
    onNewWorkout: () -> Unit,
) {
    val viewModel = koinViewModel<HomeViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomePageContent(
        state = state,
        onOpenSettings = onOpenSettings,
        onOpenWorkout = onOpenWorkout,
        onNewWorkout = onNewWorkout,
        onExerciseSelected = viewModel::onExerciseSelected,
        onMetricSelected = viewModel::onMetricSelected,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onDayClick = viewModel::onDayClick,
        onDeleteWorkout = viewModel::onDeleteWorkout,
    )
}
