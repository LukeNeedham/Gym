package com.lukeneedham.gym.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_set")
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weight: Double?,
)
