package com.lukeneedham.gym.ui.editday

import com.lukeneedham.gym.domain.DayColor

data class EditDayUiState(
    /** False until the day has been read: the name field is not filled in before that. */
    val isLoaded: Boolean,
    val name: String,
    val color: DayColor,
    val exercises: List<ExerciseItem>,
    val form: ExerciseFormState,
    /** True when the page was opened to set up a new workout. */
    val isNew: Boolean = false,
    /** False while a new workout has no name yet: it is not stored, so it cannot have exercises. */
    val isSaved: Boolean = true,
)

/** An exercise of the day in the list. */
data class ExerciseItem(
    val id: Long,
    val name: String,
    val sets: Int,
    val reps: Int,
    val baselineWeight: Double?,
    val instructions: List<String> = emptyList(),
)

/** The fields to add an exercise, or to change one when [editingId] is set. All of them are what was typed. */
data class ExerciseFormState(
    val editingId: Long?,
    val name: String,
    val sets: String,
    val reps: String,
    val weight: String,
    /** The instructions of the exercise, each one typed in its own field. */
    val instructions: List<String> = emptyList(),
    /** What was typed in the field for a new instruction. */
    val newInstruction: String = "",
) {
    val canSave: Boolean
        get() = name.isNotBlank() && (sets.trim().toIntOrNull() ?: 0) > 0 && (reps.trim().toIntOrNull() ?: 0) > 0

    companion object {
        val empty = ExerciseFormState(editingId = null, name = "", sets = "3", reps = "8", weight = "")
    }
}
