package com.lukeneedham.gym.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.gym.domain.ActiveWorkoutRepository
import com.lukeneedham.gym.domain.CompletedSet
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DateProvider
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.domain.WorkoutDay
import com.lukeneedham.gym.domain.WorkoutProgress
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.components.toSummary
import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.format.parseDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Runs the workout of the sheet at the bottom of the app: pick a day, then each exercise and each of its sets, one after the other.
 * The workout in progress is saved after every set, so leaving the app or the sheet loses nothing. It becomes a workout that was
 * done once it is finished (or finished early); until then it can be thrown away.
 */
class WorkoutSheetViewModel(
    private val repository: GymRepository,
    private val activeWorkoutRepository: ActiveWorkoutRepository,
    private val dateProvider: DateProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<WorkoutSheetUiState>(WorkoutSheetUiState.Loading)
    val uiState: StateFlow<WorkoutSheetUiState> = _uiState.asStateFlow()

    private val _isExpanded = MutableStateFlow(false)

    /** Whether the sheet covers the page, or only its tab at the bottom shows. */
    val isExpanded: StateFlow<Boolean> = _isExpanded.asStateFlow()

    private var days: List<DaySummary> = emptyList()
    private var day: WorkoutDay? = null
    private var progress: WorkoutProgress? = null

    init {
        viewModelScope.launch {
            restore()
            repository.observeDays().collect { list ->
                days = list.map { it.toSummary() }
                _uiState.update { state -> if (state is WorkoutSheetUiState.Idle) WorkoutSheetUiState.Idle(days) else state }
            }
        }
    }

    /** Picks up the workout that was in progress when the app was left. */
    private suspend fun restore() {
        val saved = activeWorkoutRepository.get()
        if (saved == null) {
            _uiState.value = WorkoutSheetUiState.Idle(days)
            return
        }
        val loaded = repository.getDay(saved.dayId)
        if (loaded == null || loaded.exercises.isEmpty()) {
            // The day was deleted in the meantime: what was done is still worth keeping
            if (saved.sets.isNotEmpty()) repository.saveWorkout(saved.toCompletedWorkout())
            activeWorkoutRepository.clear()
            _uiState.value = WorkoutSheetUiState.Idle(days)
            return
        }
        day = loaded
        // A workout saved before the exercises could be done in any order: those before the current one were done
        progress = if (saved.completedExerciseIds.isEmpty() && saved.exerciseIndex > 0) {
            saved.copy(completedExerciseIds = loaded.exercises.take(saved.exerciseIndex).map { it.id })
        } else {
            saved
        }
        if (saved.exerciseIndex >= loaded.exercises.size) {
            finish()
        } else {
            showExercise()
        }
    }

    fun onExpandedChange(expanded: Boolean) {
        _isExpanded.value = expanded
    }

    fun onStartDay(dayId: Long) {
        if (_uiState.value !is WorkoutSheetUiState.Idle) return
        _uiState.value = WorkoutSheetUiState.Loading
        viewModelScope.launch {
            val loaded = repository.getDay(dayId)
            if (loaded == null || loaded.exercises.isEmpty()) {
                _uiState.value = WorkoutSheetUiState.Empty(dayName = loaded?.name.orEmpty(), workoutColor = loaded?.color)
                return@launch
            }
            day = loaded
            progress = WorkoutProgress(
                dayId = loaded.id,
                dayName = loaded.name,
                color = loaded.color,
                date = dateProvider.today(),
                startedTime = dateProvider.now(),
                exerciseIndex = 0,
                setNumber = 1,
                sets = emptyList(),
            )
            persist()
            showExercise()
        }
    }

    /** Goes back to the days, from the message that the day has no exercises. */
    fun onPickAnotherDay() {
        if (_uiState.value is WorkoutSheetUiState.Empty) _uiState.value = WorkoutSheetUiState.Idle(days)
    }

    /** Closes the message that the workout is saved: the sheet goes down and the days are there for the next one. */
    fun onFinishedDone() {
        if (_uiState.value !is WorkoutSheetUiState.Finished) return
        _uiState.value = WorkoutSheetUiState.Idle(days)
        _isExpanded.value = false
    }

    /** Shows the current set of the current exercise: with what was done of it before, or else the weight of the last workout. */
    private suspend fun showExercise() {
        val loaded = day ?: return
        val current = progress ?: return
        val exercise = loaded.exercises[current.exerciseIndex]
        // A set that was done in this workout wins over the plan: the weight is rarely changed between sets
        val previous = current.sets.lastOrNull { it.exerciseName == exercise.name }
        val upNext = loaded.exercises.firstOrNull { it.id != exercise.id && it.id !in current.completedExerciseIds }
        val weight = if (previous != null) previous.weight else repository.lastWeight(exercise.name) ?: exercise.baselineWeight
        _uiState.value = WorkoutSheetUiState.Active(
            dayName = loaded.name,
            color = loaded.color,
            exerciseName = exercise.name,
            exerciseNumber = current.exerciseIndex + 1,
            exerciseCount = loaded.exercises.size,
            setNumber = current.setNumber,
            setCount = exercise.sets,
            nextExerciseName = upNext?.name,
            repsInput = (previous?.reps ?: exercise.reps).toString(),
            weightInput = weight?.let(::formatWeight).orEmpty(),
            setsDone = current.sets.size,
            progressSets = countPlannedSetsDone(loaded, current.sets),
            totalSets = loaded.exercises.sumOf { it.sets },
            instructions = exercise.instructions,
            exercises = loaded.exercises.mapIndexed { index, planned ->
                val status = when {
                    index == current.exerciseIndex -> ExerciseListItem.Status.Current
                    planned.id in current.completedExerciseIds -> ExerciseListItem.Status.Done
                    else -> ExerciseListItem.Status.NotStarted
                }
                ExerciseListItem(name = planned.name, status = status)
            },
        )
    }

    /** The menu icon of the sheet: shows the list of the exercises of the day (opening the sheet), or goes back to the exercise. */
    fun onToggleExercises() {
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        if (state.isCompleting) return
        val show = !(state.isShowingExercises && _isExpanded.value)
        updateActive { it.copy(isShowingExercises = show) }
        if (show) _isExpanded.value = true
    }

    /** Jumps to an exercise of the list, in any order: the one that is up next is still the first that is not done. */
    fun onJumpToExercise(index: Int) {
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        val loaded = day ?: return
        val current = progress ?: return
        if (state.isCompleting || index !in loaded.exercises.indices) return
        if (index == current.exerciseIndex) {
            updateActive { it.copy(isShowingExercises = false) }
            return
        }
        val next = current.copy(exerciseIndex = index, setNumber = setNumberToResume(loaded, current, index))
        progress = next
        persist()
        viewModelScope.launch { showExercise() }
    }

    /** The set to do next of an exercise: after the ones that were done before leaving it, or the first if it was all done. */
    private fun setNumberToResume(loaded: WorkoutDay, current: WorkoutProgress, index: Int): Int {
        val exercise = loaded.exercises[index]
        val done = current.sets.count { it.exerciseName == exercise.name }
        return if (done >= exercise.sets) 1 else done + 1
    }

    fun onRepsChange(reps: String) {
        updateActive { it.copy(repsInput = reps) }
    }

    fun onWeightChange(weight: String) {
        updateActive { it.copy(weightInput = weight) }
    }

    fun onEditInstructions() {
        updateActive { it.copy(isEditingInstructions = true) }
    }

    fun onDoneEditingInstructions() {
        updateActive { it.copy(isEditingInstructions = false, newInstruction = "") }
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
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        val text = state.newInstruction.trim()
        if (text.isEmpty()) return
        updateActive { it.copy(newInstruction = "") }
        changeInstructions { it + text }
    }

    /** Shows the changed instructions at once, and saves them with the exercise: the next workout has them too. */
    private fun changeInstructions(change: (List<String>) -> List<String>) {
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        val loaded = day ?: return
        val current = progress ?: return
        val instructions = change(state.instructions)
        _uiState.value = state.copy(instructions = instructions)
        // A field that was emptied stays on the page while it is typed in, but is not kept
        val saved = instructions.map { it.trim() }.filter { it.isNotEmpty() }
        val exercise = loaded.exercises[current.exerciseIndex]
        day = loaded.copy(exercises = loaded.exercises.map { if (it.id == exercise.id) it.copy(instructions = saved) else it })
        viewModelScope.launch { repository.saveInstructions(exercise.id, saved) }
    }

    private fun updateActive(change: (WorkoutSheetUiState.Active) -> WorkoutSheetUiState.Active) {
        _uiState.update { state -> if (state is WorkoutSheetUiState.Active) change(state) else state }
    }

    fun onSaveSet() {
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        val current = progress ?: return
        if (!state.canSaveSet) return
        val set = CompletedSet(
            exerciseName = state.exerciseName,
            setNumber = state.setNumber,
            reps = state.repsInput.trim().toInt(),
            weight = parseDecimal(state.weightInput),
        )
        if (state.setNumber < state.setCount) {
            progress = current.copy(sets = current.sets + set, setNumber = current.setNumber + 1)
            persist()
            // The next set of the same exercise starts with what was just done
            _uiState.value = state.copy(
                setNumber = state.setNumber + 1,
                setsDone = state.setsDone + 1,
                progressSets = progressSetsNow(),
            )
        } else {
            progress = current.copy(sets = current.sets + set)
            // The last dot finishes its animation before the next exercise slides in
            _uiState.value = state.copy(setsDone = state.setsDone + 1, progressSets = progressSetsNow(), isCompleting = true)
        }
    }

    private fun progressSetsNow(): Int {
        val loaded = day ?: return 0
        return countPlannedSetsDone(loaded, progress?.sets.orEmpty())
    }

    /** The sets done that the plan asks for: going back to a finished exercise does not count its sets twice. */
    private fun countPlannedSetsDone(loaded: WorkoutDay, sets: List<CompletedSet>): Int {
        val done = sets.groupingBy { it.exerciseName }.eachCount()
        return loaded.exercises.groupBy { it.name }
            .map { (name, planned) -> minOf(done[name] ?: 0, planned.sumOf { it.sets }) }
            .sum()
    }

    /** The last dot of the exercise has finished its animation (the page waits for it, as the speed of animations is its setting): on to the next. */
    fun onSetDotsAnimated() {
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        if (!state.isCompleting) return
        nextExercise()
    }

    fun onSkipExercise() {
        if (_uiState.value !is WorkoutSheetUiState.Active) return
        nextExercise()
    }

    fun onFinishEarly() {
        if (_uiState.value !is WorkoutSheetUiState.Active) return
        finish()
    }

    fun onDiscard() {
        updateActive { it.copy(isConfirmingDiscard = true) }
    }

    fun onDiscardCancel() {
        updateActive { it.copy(isConfirmingDiscard = false) }
    }

    fun onDiscardConfirm() {
        val state = _uiState.value as? WorkoutSheetUiState.Active ?: return
        if (!state.isConfirmingDiscard) return
        progress = null
        day = null
        _uiState.value = WorkoutSheetUiState.Idle(days)
        _isExpanded.value = false
        viewModelScope.launch { activeWorkoutRepository.clear() }
    }

    private fun nextExercise() {
        val loaded = day ?: return
        val current = progress ?: return
        val doneIds = (current.completedExerciseIds + loaded.exercises[current.exerciseIndex].id).distinct()
        // The next exercise is the first one that is not done, which is not always the one that follows in the plan
        val nextIndex = loaded.exercises.indexOfFirst { it.id !in doneIds }
        if (nextIndex < 0) {
            progress = current.copy(completedExerciseIds = doneIds)
            finish()
            return
        }
        progress = current.copy(
            completedExerciseIds = doneIds,
            exerciseIndex = nextIndex,
            setNumber = setNumberToResume(loaded, current, nextIndex),
        )
        persist()
        // The page stays as it is while the next exercise is read, so that it can slide out
        viewModelScope.launch { showExercise() }
    }

    private fun finish() {
        val current = progress ?: return
        _uiState.value = WorkoutSheetUiState.Loading
        viewModelScope.launch {
            if (current.sets.isNotEmpty()) repository.saveWorkout(current.toCompletedWorkout())
            activeWorkoutRepository.clear()
            progress = null
            day = null
            _uiState.value = WorkoutSheetUiState.Finished(
                dayName = current.dayName,
                setsSaved = current.sets.size,
                workoutColor = current.color,
            )
        }
    }

    /** Saves where the workout is, so that nothing done so far is lost. */
    private fun persist() {
        val current = progress ?: return
        viewModelScope.launch { activeWorkoutRepository.save(current) }
    }

    private fun WorkoutProgress.toCompletedWorkout() = CompletedWorkout(
        id = 0,
        dayName = dayName,
        color = color,
        date = date,
        sets = sets,
        startedTime = startedTime,
        completedTime = dateProvider.now(),
    )
}
