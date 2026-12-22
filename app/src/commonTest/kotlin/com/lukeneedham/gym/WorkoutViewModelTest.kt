package com.lukeneedham.gym

import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.PlannedExercise
import com.lukeneedham.gym.domain.WorkoutDay
import com.lukeneedham.gym.ui.workout.WorkoutUiState
import com.lukeneedham.gym.ui.workout.WorkoutViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModelTest {

    private val today = LocalDate(2026, 12, 22)

    private val pushDay = WorkoutDay(
        id = 1,
        name = "Push day",
        color = DayColor.Red,
        exercises = listOf(
            PlannedExercise(id = 1, dayId = 1, name = "Bench press", sets = 2, reps = 8, baselineWeight = 60.0),
            PlannedExercise(id = 2, dayId = 1, name = "Push ups", sets = 1, reps = 15, baselineWeight = null),
        ),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(repository: FakeGymRepository) =
        WorkoutViewModel(dayId = 1, repository = repository, dateProvider = FixedDateProvider(today))

    @Test
    fun aDayWithoutExercisesHasNothingToDo() {
        val repository = FakeGymRepository(listOf(pushDay.copy(exercises = emptyList())))
        assertIs<WorkoutUiState.Empty>(viewModel(repository).uiState.value)
    }

    @Test
    fun theWeightStartsAtTheBaseline() {
        val state = viewModel(FakeGymRepository(listOf(pushDay))).uiState.value
        assertIs<WorkoutUiState.Active>(state)
        assertEquals("Bench press", state.exerciseName)
        assertEquals("60", state.weightInput)
        assertEquals("8", state.repsInput)
    }

    @Test
    fun theWeightOfTheLastWorkoutReplacesTheBaseline() {
        val repository = FakeGymRepository(listOf(pushDay))
        repository.lastWeights["Bench press"] = 62.5
        val state = viewModel(repository).uiState.value
        assertIs<WorkoutUiState.Active>(state)
        assertEquals("62.5", state.weightInput)
    }

    @Test
    fun theNextSetKeepsTheWeightThatWasJustUsed() {
        val viewModel = viewModel(FakeGymRepository(listOf(pushDay)))
        viewModel.onWeightChange("65")
        viewModel.onSaveSet()
        val state = viewModel.uiState.value
        assertIs<WorkoutUiState.Active>(state)
        assertEquals(2, state.setNumber)
        assertEquals("65", state.weightInput)
    }

    @Test
    fun theLastSetSavesTheWholeWorkout() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = viewModel(repository)
        viewModel.onSaveSet() // Bench press, set 1
        viewModel.onSaveSet() // Bench press, set 2
        val second = viewModel.uiState.value
        assertIs<WorkoutUiState.Active>(second)
        assertEquals("Push ups", second.exerciseName)
        assertEquals("", second.weightInput)
        viewModel.onSaveSet() // Push ups, set 1

        assertEquals(WorkoutUiState.Finished(dayName = "Push day", setsSaved = 3), viewModel.uiState.value)
        val workout = repository.workouts.value.single()
        assertEquals(today, workout.date)
        assertEquals("Push day", workout.dayName)
        assertEquals(listOf("Bench press", "Bench press", "Push ups"), workout.sets.map { it.exerciseName })
        assertEquals(listOf(60.0, 60.0, null), workout.sets.map { it.weight })
    }

    @Test
    fun instructionsCanBeAddedChangedAndDeletedDuringTheWorkout() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = viewModel(repository)

        viewModel.onNewInstructionChange("Bench at 30 degrees")
        viewModel.onAddInstruction()
        viewModel.onNewInstructionChange("Elbows tucked")
        viewModel.onAddInstruction()
        viewModel.onInstructionChange(0, "Bench at 45 degrees")
        viewModel.onInstructionDelete(1)

        val state = viewModel.uiState.value
        assertIs<WorkoutUiState.Active>(state)
        assertEquals(listOf("Bench at 45 degrees"), state.instructions)
        assertEquals("", state.newInstruction)
        assertEquals(listOf("Bench at 45 degrees"), repository.days.value.single().exercises.first().instructions)
    }

    @Test
    fun theInstructionsOfAnExerciseAreShownWhenItStarts() {
        val withInstructions = pushDay.copy(
            exercises = pushDay.exercises.map { if (it.id == 1L) it.copy(instructions = listOf("Feet flat")) else it },
        )
        val state = viewModel(FakeGymRepository(listOf(withInstructions))).uiState.value
        assertIs<WorkoutUiState.Active>(state)
        assertEquals(listOf("Feet flat"), state.instructions)
    }

    @Test
    fun aSetWithoutRepsIsNotSaved() {
        val viewModel = viewModel(FakeGymRepository(listOf(pushDay)))
        viewModel.onRepsChange("")
        viewModel.onSaveSet()
        val state = viewModel.uiState.value
        assertIs<WorkoutUiState.Active>(state)
        assertEquals(1, state.setNumber)
        assertEquals(0, state.setsDone)
    }

    @Test
    fun finishingEarlySavesWhatWasDone() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = viewModel(repository)
        viewModel.onSaveSet()
        viewModel.onFinishEarly()
        assertEquals(1, repository.workouts.value.single().sets.size)
        assertIs<WorkoutUiState.Finished>(viewModel.uiState.value)
    }

    @Test
    fun skippingEverythingSavesNothing() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = viewModel(repository)
        viewModel.onSkipExercise()
        viewModel.onSkipExercise()
        assertEquals(emptyList(), repository.workouts.value)
        assertEquals(WorkoutUiState.Finished(dayName = "Push day", setsSaved = 0), viewModel.uiState.value)
    }
}
