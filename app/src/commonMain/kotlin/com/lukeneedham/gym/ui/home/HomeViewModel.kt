package com.lukeneedham.gym.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.ui.components.toSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(repository: GymRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeDays()
        .map { days -> HomeUiState(days = days.map { it.toSummary() }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(days = emptyList()))
}
