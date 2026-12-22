package com.lukeneedham.gym.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** The workout in progress: there is never more than one, so its row always has [singleId]. */
@Entity(tableName = "active_workout")
data class ActiveWorkoutEntity(
    @PrimaryKey val id: Int = singleId,
    /** The `WorkoutProgress`, as JSON. */
    val json: String,
) {
    companion object {
        const val singleId = 1
    }
}
