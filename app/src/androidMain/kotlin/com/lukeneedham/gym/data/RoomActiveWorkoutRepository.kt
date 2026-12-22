package com.lukeneedham.gym.data

import com.lukeneedham.common.logger.Logger
import com.lukeneedham.gym.domain.ActiveWorkoutRepository
import com.lukeneedham.gym.domain.WorkoutProgress
import kotlinx.serialization.json.Json

class RoomActiveWorkoutRepository(database: GymDatabase) : ActiveWorkoutRepository {

    private val dao = database.gymDao()

    override suspend fun get(): WorkoutProgress? {
        val stored = dao.getActiveWorkout() ?: return null
        return try {
            Json.decodeFromString(WorkoutProgress.serializer(), stored.json)
        } catch (error: IllegalArgumentException) {
            // A workout that cannot be read is dropped, so that it cannot block the next one
            Logger.e("The workout in progress could not be read", error)
            null
        }
    }

    override suspend fun save(progress: WorkoutProgress) {
        dao.upsertActiveWorkout(ActiveWorkoutEntity(json = Json.encodeToString(WorkoutProgress.serializer(), progress)))
    }

    override suspend fun clear() {
        dao.deleteActiveWorkout()
    }
}
