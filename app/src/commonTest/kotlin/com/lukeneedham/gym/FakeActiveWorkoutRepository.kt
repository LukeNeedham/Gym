package com.lukeneedham.gym

import com.lukeneedham.gym.domain.ActiveWorkoutRepository
import com.lukeneedham.gym.domain.WorkoutProgress

/** Keeps the workout in progress in memory, for the tests of the ViewModels. */
class FakeActiveWorkoutRepository(var stored: WorkoutProgress? = null) : ActiveWorkoutRepository {

    override suspend fun get(): WorkoutProgress? = stored

    override suspend fun save(progress: WorkoutProgress) {
        stored = progress
    }

    override suspend fun clear() {
        stored = null
    }
}
