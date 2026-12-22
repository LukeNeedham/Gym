package com.lukeneedham.gym.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DateProvider
import com.lukeneedham.gym.domain.GymRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class CalendarViewModel(
    private val repository: GymRepository,
    dateProvider: DateProvider,
) : ViewModel() {

    private val today = dateProvider.today()

    /** What the person looks at: a month (its 1st) and a day. */
    private data class View(val month: LocalDate, val selected: LocalDate)

    private val view = MutableStateFlow(View(month = firstOfMonth(today), selected = today))

    val uiState: StateFlow<CalendarUiState> = combine(repository.observeWorkouts(), view) { workouts, view ->
        buildState(workouts, view)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), buildState(emptyList(), view.value))

    fun onPreviousMonth() = moveMonth(-1)

    fun onNextMonth() = moveMonth(1)

    private fun moveMonth(months: Int) {
        view.update { current ->
            val month = current.month.plus(months, DateTimeUnit.MONTH)
            // Today when it is in the month, otherwise the 1st: something is always selected
            val selected = if (firstOfMonth(today) == month) today else month
            View(month = month, selected = selected)
        }
    }

    fun onDayClick(dayOfMonth: Int) {
        view.update { current -> current.copy(selected = LocalDate(current.month.year, current.month.month, dayOfMonth)) }
    }

    fun onDeleteWorkout(workoutId: Long) {
        viewModelScope.launch { repository.deleteWorkout(workoutId) }
    }

    private fun buildState(workouts: List<CompletedWorkout>, view: View): CalendarUiState {
        val first = view.month
        val daysInMonth = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).dayOfMonth
        val workoutsByDate = workouts.groupBy { it.date }
        val days = (1..daysInMonth).map { dayOfMonth ->
            val date = LocalDate(first.year, first.month, dayOfMonth)
            CalendarDay(
                dayOfMonth = dayOfMonth,
                color = workoutsByDate[date]?.firstOrNull()?.color,
                isToday = date == today,
                isSelected = date == view.selected,
            )
        }
        return CalendarUiState(
            year = first.year,
            monthIndex = first.month.ordinal,
            // Monday is the first day of the week, and the first entry of DayOfWeek
            leadingBlanks = first.dayOfWeek.ordinal,
            days = days,
            selectedDate = view.selected,
            selectedWorkouts = workoutsByDate[view.selected].orEmpty(),
        )
    }

    private fun firstOfMonth(date: LocalDate) = LocalDate(date.year, date.month, 1)
}
