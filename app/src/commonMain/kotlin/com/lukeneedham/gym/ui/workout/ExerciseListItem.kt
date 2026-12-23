package com.lukeneedham.gym.ui.workout

/** One exercise of the day in the list of the workout sheet, with where it stands. */
data class ExerciseListItem(val name: String, val status: Status) {

    enum class Status {
        /** Finished or skipped. */
        Done,

        /** The exercise that is being done. */
        Current,

        /** Not started yet. */
        NotStarted,
    }
}
