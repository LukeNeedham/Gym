package com.lukeneedham.gym.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.CompletedSet
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DateProvider
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.domain.WorkoutDay
import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.format.parseDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Walks through a day: each exercise, each of its sets, one after the other. The workout is saved once, at the end (or when it
 * is finished early), so leaving the page before that saves nothing.
 */
class WorkoutViewModel(
    private val dayId: Long,
    private val repository: GymRepository,
    private val dateProvider: DateProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<WorkoutUiState>(WorkoutUiState.Loading)
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    private var day: WorkoutDay? = null
    private var exerciseIndex = 0
    private var setNumber = 1
    private val completedSets = mutableListOf<CompletedSet>()

    init {
        viewModelScope.launch {
            val loaded = repository.getDay(dayId)
            if (loaded == null || loaded.exercises.isEmpty()) {
                _uiState.value = WorkoutUiState.Empty(dayName = loaded?.name.orEmpty())
                return@launch
            }
            day = loaded
            showExercise()
        }
    }

    /** Shows the first set of the current exercise, with the weight of the last time it was done (or its baseline). */
    private suspend fun showExercise() {
        val loaded = day ?: return
        val exercise = loaded.exercises[exerciseIndex]
        val weight = repository.lastWeight(exercise.name) ?: exercise.baselineWeight
        _uiState.value = WorkoutUiState.Active(
            dayName = loaded.name,
            color = loaded.color,
            exerciseName = exercise.name,
            exerciseNumber = exerciseIndex + 1,
            exerciseCount = loaded.exercises.size,
            setNumber = setNumber,
            setCount = exercise.sets,
            targetReps = exercise.reps,
            nextExerciseName = loaded.exercises.getOrNull(exerciseIndex + 1)?.name,
            repsInput = exercise.reps.toString(),
            weightInput = weight?.let(::formatWeight).orEmpty(),
            setsDone = completedSets.size,
            instructions = exercise.instructions,
        )
    }

    fun onRepsChange(reps: String) {
        updateActive { it.copy(repsInput = reps) }
    }

    fun onWeightChange(weight: String) {
        updateActive { it.copy(weightInput = weight) }
    }

    fun onInstructionChange(index: Int, text: String) {
        changeInstructions { list -> list.mapIndexed { i, old -> if (i == index) text else old } }
    }

    fun onInstructionDelete(index: Int) {
        changeInstructions { list -> list.filterIndexed { i, _ -> i != index } }
    }

    fun onNewInstructionChange(text: String) {
        updateActive { it.copy(newInstruction = text) }
    }

    fun onAddInstruction() {
        val state = _uiState.value as? WorkoutUiState.Active ?: return
        val text = state.newInstruction.trim()
        if (text.isEmpty()) return
        updateActive { it.copy(newInstruction = "") }
        changeInstructions { it + text }
    }

    /** Shows the changed instructions at once, and saves them with the exercise: the next workout has them too. */
    private fun changeInstructions(change: (List<String>) -> List<String>) {
        val state = _uiState.value as? WorkoutUiState.Active ?: return
        val loaded = day ?: return
        val instructions = change(state.instructions)
        _uiState.value = state.copy(instructions = instructions)
        // A field that was emptied stays on the page while it is typed in, but is not kept
        val saved = instructions.map { it.trim() }.filter { it.isNotEmpty() }
        val exercise = loaded.exercises[exerciseIndex]
        day = loaded.copy(exercises = loaded.exercises.map { if (it.id == exercise.id) it.copy(instructions = saved) else it })
        viewModelScope.launch { repository.saveInstructions(exercise.id, saved) }
    }

    private fun updateActive(change: (WorkoutUiState.Active) -> WorkoutUiState.Active) {
        _uiState.update { state -> if (state is WorkoutUiState.Active) change(state) else state }
    }

    fun onSaveSet() {
        val state = _uiState.value as? WorkoutUiState.Active ?: return
        if (!state.canSaveSet) return
        completedSets += CompletedSet(
            exerciseName = state.exerciseName,
            setNumber = state.setNumber,
            reps = state.repsInput.trim().toInt(),
            weight = parseDecimal(state.weightInput),
        )
        if (state.setNumber < state.setCount) {
            // The next set of the same exercise starts with what was just done: the weight is rarely changed between sets
            setNumber++
            _uiState.value = state.copy(setNumber = setNumber, setsDone = completedSets.size)
        } else {
            nextExercise()
        }
    }

    fun onSkipExercise() {
        if (_uiState.value !is WorkoutUiState.Active) return
        nextExercise()
    }

    fun onFinishEarly() {
        if (_uiState.value !is WorkoutUiState.Active) return
        finish()
    }

    private fun nextExercise() {
        val loaded = day ?: return
        exerciseIndex++
        setNumber = 1
        if (exerciseIndex >= loaded.exercises.size) {
            finish()
            return
        }
        // Nothing can be saved while the next exercise is being read
        _uiState.value = WorkoutUiState.Loading
        viewModelScope.launch { showExercise() }
    }

    private fun finish() {
        val loaded = day ?: return
        _uiState.value = WorkoutUiState.Loading
        viewModelScope.launch {
            if (completedSets.isNotEmpty()) {
                repository.saveWorkout(
                    CompletedWorkout(
                        id = 0,
                        dayName = loaded.name,
                        color = loaded.color,
                        date = dateProvider.today(),
                        sets = completedSets.toList(),
                    ),
                )
            }
            _uiState.value = WorkoutUiState.Finished(dayName = loaded.name, setsSaved = completedSets.size)
        }
    }
}
