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
)
