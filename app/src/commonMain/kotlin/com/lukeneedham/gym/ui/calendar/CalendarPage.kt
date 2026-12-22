package com.lukeneedham.gym.ui.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun CalendarPage(onBack: () -> Unit) {
    val viewModel = koinViewModel<CalendarViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarPageContent(
        state = state,
        onBack = onBack,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onDayClick = viewModel::onDayClick,
        onDeleteWorkout = viewModel::onDeleteWorkout,
    )
}
