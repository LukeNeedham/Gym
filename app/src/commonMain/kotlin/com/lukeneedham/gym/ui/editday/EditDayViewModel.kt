package com.lukeneedham.gym.ui.editday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.domain.PlannedExercise
import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.format.parseDecimal
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditDayViewModel(
    private val dayId: Long,
    private val repository: GymRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        EditDayUiState(
            isLoaded = false,
            name = "",
            color = DayColor.Blue,
            exercises = emptyList(),
            form = ExerciseFormState.empty,
        ),
    )
    val uiState: StateFlow<EditDayUiState> = _uiState.asStateFlow()

    private val closeChannel = Channel<Unit>(Channel.BUFFERED)

    /** Emits once the day was deleted: the page goes back. */
    val closeEvents: Flow<Unit> = closeChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.observeDay(dayId).collect { day ->
                if (day == null) return@collect
                _uiState.update { state ->
                    state.copy(
                        isLoaded = true,
                        // What was typed stays: only the first read fills in the name and the colour
                        name = if (state.isLoaded) state.name else day.name,
                        color = if (state.isLoaded) state.color else day.color,
                        exercises = day.exercises.map {
                            ExerciseItem(
                                id = it.id,
                                name = it.name,
                                sets = it.sets,
                                reps = it.reps,
                                baselineWeight = it.baselineWeight,
                                instructions = it.instructions,
                            )
                        },
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
        saveDay()
    }

    fun onColorSelected(color: DayColor) {
        _uiState.update { it.copy(color = color) }
        saveDay()
    }

    private fun saveDay() {
        val state = _uiState.value
        // A day without a name is not saved: the old name stays until there is a new one
        if (state.name.isBlank()) return
        viewModelScope.launch { repository.updateDay(dayId, state.name.trim(), state.color) }
    }

    fun onFormNameChange(name: String) = updateForm { it.copy(name = name) }

    fun onFormSetsChange(sets: String) = updateForm { it.copy(sets = sets) }

    fun onFormRepsChange(reps: String) = updateForm { it.copy(reps = reps) }

    fun onFormWeightChange(weight: String) = updateForm { it.copy(weight = weight) }

    fun onFormInstructionChange(index: Int, text: String) = updateForm { form ->
        form.copy(instructions = form.instructions.mapIndexed { i, old -> if (i == index) text else old })
    }

    fun onFormInstructionDelete(index: Int) = updateForm { form ->
        form.copy(instructions = form.instructions.filterIndexed { i, _ -> i != index })
    }

    fun onFormNewInstructionChange(text: String) = updateForm { it.copy(newInstruction = text) }

    fun onFormAddInstruction() = updateForm { form ->
        val text = form.newInstruction.trim()
        if (text.isEmpty()) form else form.copy(instructions = form.instructions + text, newInstruction = "")
    }

    private fun updateForm(change: (ExerciseFormState) -> ExerciseFormState) {
        _uiState.update { it.copy(form = change(it.form)) }
    }

    fun onSaveExercise() {
        val form = _uiState.value.form
        if (!form.canSave) return
        val weightText = form.weight.trim()
        val weight = parseDecimal(weightText)
        // A weight that is typed but is not a number is not saved as "no weight"
        if (weightText.isNotEmpty() && weight == null) return
        val exercise = PlannedExercise(
            id = form.editingId ?: 0,
            dayId = dayId,
            name = form.name.trim(),
            sets = form.sets.trim().toInt(),
            reps = form.reps.trim().toInt(),
            baselineWeight = weight,
            // An instruction that was typed but not added yet is not lost
            instructions = (form.instructions + form.newInstruction).map { it.trim() }.filter { it.isNotEmpty() },
        )
        viewModelScope.launch {
            repository.saveExercise(exercise)
            _uiState.update { it.copy(form = ExerciseFormState.empty) }
        }
    }

    fun onEditExercise(exerciseId: Long) {
        val exercise = _uiState.value.exercises.firstOrNull { it.id == exerciseId } ?: return
        _uiState.update {
            it.copy(
                form = ExerciseFormState(
                    editingId = exercise.id,
                    name = exercise.name,
                    sets = exercise.sets.toString(),
                    reps = exercise.reps.toString(),
                    weight = exercise.baselineWeight?.let(::formatWeight).orEmpty(),
                    instructions = exercise.instructions,
                ),
            )
        }
    }

    fun onCancelEdit() {
        _uiState.update { it.copy(form = ExerciseFormState.empty) }
    }

    fun onDeleteExercise(exerciseId: Long) {
        viewModelScope.launch {
            repository.deleteExercise(exerciseId)
            // The exercise that was being changed is gone: the form goes back to adding
            _uiState.update { if (it.form.editingId == exerciseId) it.copy(form = ExerciseFormState.empty) else it }
        }
    }

    fun onDeleteDay() {
        viewModelScope.launch {
            repository.deleteDay(dayId)
            closeChannel.send(Unit)
        }
    }
}
