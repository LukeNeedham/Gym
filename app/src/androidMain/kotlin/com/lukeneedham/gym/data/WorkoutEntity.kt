package com.lukeneedham.gym.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayName: String,
    /** The name of a `DayColor`. */
    val color: String,
    /** An ISO date (`2026-12-22`), which sorts the same as the dates do. */
    val date: String,
    /** The time of day the workout was started (`18:05`), null for a workout saved before it was kept. */
    val startedTime: String? = null,
    /** The time of day the workout was finished (`18:45`), null for a workout saved before it was kept. */
    val completedTime: String? = null,
)
