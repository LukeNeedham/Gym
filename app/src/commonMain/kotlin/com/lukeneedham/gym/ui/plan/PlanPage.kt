package com.lukeneedham.gym.ui.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun PlanPage(onBack: () -> Unit, onOpenDay: (dayId: Long) -> Unit) {
    val viewModel = koinViewModel<PlanViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.openDayEvents.collect { dayId -> onOpenDay(dayId) }
    }
    PlanPageContent(
        state = state,
        onBack = onBack,
        onOpenDay = onOpenDay,
        onNewDayNameChange = viewModel::onNewDayNameChange,
        onAddDay = viewModel::onAddDay,
    )
}
