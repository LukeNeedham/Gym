package com.lukeneedham.gym.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DayEntity::class, ExerciseEntity::class, WorkoutEntity::class, WorkoutSetEntity::class, ActiveWorkoutEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun gymDao(): GymDao
}
