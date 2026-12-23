package com.lukeneedham.gym.ui.workout

import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.ui.components.DaySummary
import com.lukeneedham.gym.ui.format.parseDecimal

/** What the workout sheet shows: the day to pick when no workout is in progress, otherwise the set that is being done. */
sealed interface WorkoutSheetUiState {

    /** The colour of the workout that is shown, or null when there is none: the sheet takes its colours from it. */
    val workoutColor: DayColor? get() = null

    /** The workout in progress is being read, or the finished workout is being saved. */
    data object Loading : WorkoutSheetUiState

    /** No workout is in progress: the days of the plan to start one from. */
    data class Idle(val days: List<DaySummary>) : WorkoutSheetUiState

    /** The day that was picked has no exercises, so there is nothing to do. */
    data class Empty(val dayName: String, override val workoutColor: DayColor? = null) : WorkoutSheetUiState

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
        /** The name of the first exercise that is not done yet, apart from this one, or null when there is none. */
        val nextExerciseName: String?,
        /** What is in the fields: filled in from the plan and the last workout, and changed by typing. */
        val repsInput: String,
        val weightInput: String,
        /** How many sets were saved so far in this workout. */
        val setsDone: Int,
        /** How many planned sets of the workout are done, and how many there are: a set done again counts once. */
        val progressSets: Int = 0,
        val totalSets: Int = 0,
        /** The instructions of the exercise: they can be changed at any time during the workout. */
        val instructions: List<String> = emptyList(),
        /** True while the instructions are being edited: otherwise they are only read. */
        val isEditingInstructions: Boolean = false,
        /** What was typed in the field for a new instruction. */
        val newInstruction: String = "",
        /** True while the person is asked to confirm that the workout is thrown away. */
        val isConfirmingDiscard: Boolean = false,
        /** True from the last set of the exercise being saved until the next exercise slides in: all its dots show as done. */
        val isCompleting: Boolean = false,
        /** Every exercise of the day, in the order of the plan, with where it stands. */
        val exercises: List<ExerciseListItem> = emptyList(),
        /** True while the sheet shows the list of the exercises of the day, to jump to one, in place of the exercise. */
        val isShowingExercises: Boolean = false,
    ) : WorkoutSheetUiState {
        override val workoutColor: DayColor get() = color

        /** The part of the workout that is done, from 0 to 1. */
        val progressFraction: Float
            get() = if (totalSets > 0) progressSets.toFloat() / totalSets else 0f

        /** Reps are needed. The weight may stay empty, but not hold something that is not a number. */
        val canSaveSet: Boolean
            get() = !isCompleting && (repsInput.trim().toIntOrNull() ?: 0) > 0 &&
                (weightInput.isBlank() || parseDecimal(weightInput) != null)
    }

    /** The workout was saved. */
    data class Finished(val dayName: String, val setsSaved: Int, override val workoutColor: DayColor) : WorkoutSheetUiState
}
