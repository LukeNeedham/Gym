package com.lukeneedham.gym.ui.workout

import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.format.parseDecimal

sealed interface WorkoutUiState {

    /** The day is being read, or the finished workout is being saved. */
    data object Loading : WorkoutUiState

    /** The day has no exercises, so there is nothing to do. */
    data class Empty(val dayName: String) : WorkoutUiState

    /** One set of one exercise is waiting to be filled in and saved. */
    data class Active(
        val dayName: String,
        val color: DayColor,
        val exerciseName: String,
        /** Counted from 1. */
        val exerciseNumber: Int,
        val exerciseCount: Int,
        /** Counted from 1. */
        val setNumber: Int,
        val setCount: Int,
        val targetReps: Int,
        /** The name of the exercise after this one, or null when this is the last. */
        val nextExerciseName: String?,
        /** What is in the fields: filled in from the plan and the last workout, and changed by typing. */
        val repsInput: String,
        val weightInput: String,
        /** How many sets were saved so far in this workout. */
        val setsDone: Int,
        /** The instructions of the exercise: they can be changed at any time during the workout. */
        val instructions: List<String> = emptyList(),
        /** What was typed in the field for a new instruction. */
        val newInstruction: String = "",
    ) : WorkoutUiState {
        /** Reps are needed. The weight may stay empty, but not hold something that is not a number. */
        val canSaveSet: Boolean
            get() = (repsInput.trim().toIntOrNull() ?: 0) > 0 &&
                (weightInput.isBlank() || parseDecimal(weightInput) != null)
    }

    /** The workout was saved. */
    data class Finished(val dayName: String, val setsSaved: Int) : WorkoutUiState
}
