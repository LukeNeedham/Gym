package com.lukeneedham.gym.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "planned_exercise")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayId: Long,
    val name: String,
    val sets: Int,
    val reps: Int,
    val baselineWeight: Double?,
    /** The instructions, one on each line. */
    val instructions: String = "",
)
