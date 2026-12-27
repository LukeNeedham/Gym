package com.lukeneedham.gym.data

import com.lukeneedham.gym.domain.CompletedSet
import com.lukeneedham.gym.domain.CompletedWorkout
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.GymRepository
import com.lukeneedham.gym.domain.PlannedExercise
import com.lukeneedham.gym.domain.WorkoutDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class RoomGymRepository(database: GymDatabase) : GymRepository {

    private val dao = database.gymDao()

    override fun observeDays(): Flow<List<WorkoutDay>> =
        combine(dao.observeDays(), dao.observeExercises()) { days, exercises ->
            val exercisesByDay = exercises.groupBy { it.dayId }
            days.map { day -> day.toDomain(exercisesByDay[day.id].orEmpty()) }
        }

    override fun observeDay(dayId: Long): Flow<WorkoutDay?> =
        observeDays().map { days -> days.firstOrNull { it.id == dayId } }

    override suspend fun getDay(dayId: Long): WorkoutDay? {
        val day = dao.getDay(dayId) ?: return null
        return day.toDomain(dao.getExercises(dayId))
    }

    override suspend fun addDay(name: String, color: DayColor): Long =
        dao.insertDay(DayEntity(name = name, color = color.name))

    override suspend fun updateDay(dayId: Long, name: String, color: DayColor) {
        dao.updateDay(DayEntity(id = dayId, name = name, color = color.name))
    }

    override suspend fun deleteDay(dayId: Long) {
        dao.deleteDay(dayId)
    }

    override suspend fun saveExercise(exercise: PlannedExercise) {
        dao.upsertExercise(
            ExerciseEntity(
                id = exercise.id,
                dayId = exercise.dayId,
                name = exercise.name,
                sets = exercise.sets,
                reps = exercise.reps,
                baselineWeight = exercise.baselineWeight,
                instructions = exercise.instructions.toStoredText(),
            ),
        )
    }

    override suspend fun saveInstructions(exerciseId: Long, instructions: List<String>) {
        dao.updateInstructions(exerciseId, instructions.toStoredText())
    }

    override suspend fun deleteExercise(exerciseId: Long) {
        dao.deleteExercise(exerciseId)
    }

    override suspend fun lastWeight(exerciseName: String): Double? = dao.lastWeight(exerciseName)

    override suspend fun saveWorkout(workout: CompletedWorkout) {
        val entity = WorkoutEntity(dayName = workout.dayName, color = workout.color.name, date = workout.date.toString(),
            startedTime = workout.startedTime?.toString(),
            completedTime = workout.completedTime?.toString(),
        )
        val sets = workout.sets.map { set ->
            WorkoutSetEntity(
                workoutId = 0,
                exerciseName = set.exerciseName,
                setNumber = set.setNumber,
                reps = set.reps,
                weight = set.weight,
            )
        }
        dao.insertWorkoutWithSets(entity, sets)
    }

    override suspend fun deleteWorkout(workoutId: Long) {
        dao.deleteWorkout(workoutId)
    }

    override fun observeWorkouts(): Flow<List<CompletedWorkout>> =
        combine(dao.observeWorkouts(), dao.observeSets()) { workouts, sets ->
            val setsByWorkout = sets.groupBy { it.workoutId }
            workouts.map { workout ->
                CompletedWorkout(
                    id = workout.id,
                    dayName = workout.dayName,
                    color = parseColor(workout.color),
                    date = LocalDate.parse(workout.date),
                    sets = setsByWorkout[workout.id].orEmpty().map { it.toDomain() },
                    startedTime = workout.startedTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
                    completedTime = workout.completedTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
                )
            }
        }

    private fun DayEntity.toDomain(exercises: List<ExerciseEntity>) = WorkoutDay(
        id = id,
        name = name,
        color = parseColor(color),
        exercises = exercises.map { exercise ->
            PlannedExercise(
                id = exercise.id,
                dayId = exercise.dayId,
                name = exercise.name,
                sets = exercise.sets,
                reps = exercise.reps,
                baselineWeight = exercise.baselineWeight,
                instructions = exercise.instructions.lines().filter { it.isNotBlank() },
            )
        },
    )

    private fun WorkoutSetEntity.toDomain() = CompletedSet(
        exerciseName = exerciseName,
        setNumber = setNumber,
        reps = reps,
        weight = weight,
    )

    /** One instruction on each line: an instruction is typed in a one line field, so it has no line break of its own. */
    private fun List<String>.toStoredText(): String = map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")

    private fun parseColor(name: String): DayColor = DayColor.entries.firstOrNull { it.name == name } ?: DayColor.Blue
}
