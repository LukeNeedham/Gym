package com.lukeneedham.gym.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.ui.components.toSummary
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanViewModel(private val repository: GymRepository) : ViewModel() {

    private val newDayName = MutableStateFlow("")

    val uiState: StateFlow<PlanUiState> = combine(repository.observeDays(), newDayName) { days, name ->
        PlanUiState(days = days.map { it.toSummary() }, newDayName = name)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanUiState(days = emptyList(), newDayName = ""))

    private val openDayChannel = Channel<Long>(Channel.BUFFERED)

    /** The id of a day that was just added, so that the page opens it to fill in its exercises. */
    val openDayEvents: Flow<Long> = openDayChannel.receiveAsFlow()

    fun onNewDayNameChange(name: String) {
        newDayName.value = name
    }

    fun onAddDay() {
        val name = newDayName.value.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            // Every new day gets the next colour, so that the days of a plan are easy to tell apart
            val dayCount = repository.observeDays().first().size
            val color = DayColor.entries[dayCount % DayColor.entries.size]
            val dayId = repository.addDay(name, color)
            newDayName.value = ""
            openDayChannel.send(dayId)
        }
    }
}
