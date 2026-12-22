package com.lukeneedham.gym.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun HomePage(
    onStartWorkout: (dayId: Long) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenPlan: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val viewModel = koinViewModel<HomeViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomePageContent(
        state = state,
        onStartWorkout = onStartWorkout,
        onOpenHistory = onOpenHistory,
        onOpenProgress = onOpenProgress,
        onOpenPlan = onOpenPlan,
        onOpenSettings = onOpenSettings,
    )
}
