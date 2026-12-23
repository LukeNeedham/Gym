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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class EditDayViewModel(
    private val dayId: Long,
    private val repository: GymRepository,
) : ViewModel() {

    /** Null until a new workout is stored, which happens once it has a name. */
    private var storedId: Long? = dayId.takeIf { it != newDayId }

    /** One save at a time, so that typing a name adds the new workout only once. */
    private val saveMutex = Mutex()

    private val _uiState = MutableStateFlow(
        EditDayUiState(
            isLoaded = false,
            name = "",
            color = DayColor.Blue,
            exercises = emptyList(),
            form = ExerciseFormState.empty,
            isNew = dayId == newDayId,
            isSaved = dayId != newDayId,
        ),
    )
    val uiState: StateFlow<EditDayUiState> = _uiState.asStateFlow()

    private val closeChannel = Channel<Unit>(Channel.BUFFERED)

    /** Emits once the day was deleted: the page goes back. */
    val closeEvents: Flow<Unit> = closeChannel.receiveAsFlow()

    init {
        val id = storedId
        if (id != null) observe(id) else prepareNewDay()
    }

    private fun prepareNewDay() {
        viewModelScope.launch {
            // Every new workout gets the next colour, so that the workouts are easy to tell apart
            val count = repository.observeDays().first().size
            _uiState.update { it.copy(isLoaded = true, color = DayColor.entries[count % DayColor.entries.size]) }
        }
    }

    private fun observe(id: Long) {
        viewModelScope.launch {
            repository.observeDay(id).collect { day ->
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
        viewModelScope.launch {
            saveMutex.withLock {
                val state = _uiState.value
                // A workout without a name is not saved: the old name stays until there is a new one
                if (state.name.isBlank()) return@withLock
                val id = storedId
                if (id != null) {
                    repository.updateDay(id, state.name.trim(), state.color)
                } else {
                    val added = repository.addDay(state.name.trim(), state.color)
                    storedId = added
                    _uiState.update { it.copy(isSaved = true) }
                    observe(added)
                }
            }
        }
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
        val workoutId = storedId ?: return
        val exercise = PlannedExercise(
            id = form.editingId ?: 0,
            dayId = workoutId,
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
        val id = storedId ?: return
        viewModelScope.launch {
            repository.deleteDay(id)
            closeChannel.send(Unit)
        }
    }

    companion object {
        /** The id the page is opened with to set up a new workout: stored ids start at 1. */
        const val newDayId = 0L
    }
}
