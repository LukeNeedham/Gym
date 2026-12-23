package com.lukeneedham.gym

import com.lukeneedham.gym.domain.CompletedSet
import com.lukeneedham.gym.domain.DayColor
import com.lukeneedham.gym.domain.PlannedExercise
import com.lukeneedham.gym.domain.WorkoutDay
import com.lukeneedham.gym.domain.WorkoutProgress
import com.lukeneedham.gym.ui.workout.ExerciseListItem
import com.lukeneedham.gym.ui.workout.WorkoutSheetUiState
import com.lukeneedham.gym.ui.workout.WorkoutSheetViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutSheetViewModelTest {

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

    private fun viewModel(
        repository: FakeGymRepository,
        active: FakeActiveWorkoutRepository = FakeActiveWorkoutRepository(),
    ) = WorkoutSheetViewModel(repository = repository, activeWorkoutRepository = active, dateProvider = FixedDateProvider(today))

    /** A view model with the push day started. */
    private fun started(
        repository: FakeGymRepository = FakeGymRepository(listOf(pushDay)),
        active: FakeActiveWorkoutRepository = FakeActiveWorkoutRepository(),
    ): WorkoutSheetViewModel {
        val viewModel = viewModel(repository, active)
        viewModel.onStartDay(1)
        return viewModel
    }

    @Test
    fun withoutAWorkoutTheDaysAreOffered() {
        val state = viewModel(FakeGymRepository(listOf(pushDay))).uiState.value
        assertIs<WorkoutSheetUiState.Idle>(state)
        assertEquals(listOf("Push day"), state.days.map { it.name })
    }

    @Test
    fun aDayWithoutExercisesHasNothingToDo() {
        val viewModel = viewModel(FakeGymRepository(listOf(pushDay.copy(exercises = emptyList()))))
        viewModel.onStartDay(1)
        assertIs<WorkoutSheetUiState.Empty>(viewModel.uiState.value)
        viewModel.onPickAnotherDay()
        assertIs<WorkoutSheetUiState.Idle>(viewModel.uiState.value)
    }

    @Test
    fun theWeightStartsAtTheBaseline() {
        val state = started().uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        assertEquals("Bench press", state.exerciseName)
        assertEquals("60", state.weightInput)
        assertEquals("8", state.repsInput)
    }

    @Test
    fun theWeightOfTheLastWorkoutReplacesTheBaseline() {
        val repository = FakeGymRepository(listOf(pushDay))
        repository.lastWeights["Bench press"] = 62.5
        val state = started(repository).uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        assertEquals("62.5", state.weightInput)
    }

    @Test
    fun theNextSetKeepsTheWeightThatWasJustUsed() {
        val viewModel = started()
        viewModel.onWeightChange("65")
        viewModel.onSaveSet()
        val state = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        assertEquals(2, state.setNumber)
        assertEquals("65", state.weightInput)
    }

    @Test
    fun everySetIsSavedAsTheWorkoutIsInProgress() {
        val active = FakeActiveWorkoutRepository()
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = started(repository, active)
        assertEquals(0, active.stored?.sets?.size)

        viewModel.onWeightChange("65")
        viewModel.onSaveSet()

        val stored = active.stored
        assertEquals(1, stored?.sets?.size)
        assertEquals(2, stored?.setNumber)
        // Not a completed workout: it only counts once it is finished
        assertEquals(emptyList(), repository.workouts.value)
    }

    @Test
    fun theProgressFillsWithEverySet() {
        val viewModel = started()
        fun active() = viewModel.uiState.value as WorkoutSheetUiState.Active
        assertEquals(3, active().totalSets)
        assertEquals(0, active().progressSets)

        viewModel.onSaveSet()

        assertEquals(1, active().progressSets)
    }

    @Test
    fun aSetDoneAgainCountsOnceTowardsTheProgress() {
        val viewModel = started()
        fun active() = viewModel.uiState.value as WorkoutSheetUiState.Active
        viewModel.onSaveSet()
        viewModel.onSaveSet()
        viewModel.onSetDotsAnimated()
        viewModel.onJumpToExercise(0)

        viewModel.onSaveSet()

        assertEquals(2, active().progressSets)
    }

    @Test
    fun aWorkoutInProgressIsPickedUpAgainWhereItWasLeft() {
        val active = FakeActiveWorkoutRepository(
            WorkoutProgress(
                dayId = 1,
                dayName = "Push day",
                color = DayColor.Red,
                date = today,
                exerciseIndex = 0,
                setNumber = 2,
                sets = listOf(CompletedSet(exerciseName = "Bench press", setNumber = 1, reps = 7, weight = 65.0)),
            ),
        )
        val state = viewModel(FakeGymRepository(listOf(pushDay)), active).uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        assertEquals("Bench press", state.exerciseName)
        assertEquals(2, state.setNumber)
        assertEquals(1, state.setsDone)
        assertEquals("65", state.weightInput)
        assertEquals("7", state.repsInput)
    }

    @Test
    fun theLastSetSavesTheWholeWorkoutAndEndsTheOneInProgress() {
        val repository = FakeGymRepository(listOf(pushDay))
        val active = FakeActiveWorkoutRepository()
        val viewModel = started(repository, active)
        viewModel.onSaveSet() // Bench press, set 1
        viewModel.onSaveSet() // Bench press, set 2
        val completing = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(completing)
        assertTrue(completing.isCompleting)
        assertEquals("Bench press", completing.exerciseName)
        viewModel.onSetDotsAnimated() // The last dot finishes before the next exercise comes
        val second = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(second)
        assertEquals("Push ups", second.exerciseName)
        assertEquals("", second.weightInput)
        viewModel.onSaveSet() // Push ups, set 1
        viewModel.onSetDotsAnimated()

        assertEquals(WorkoutSheetUiState.Finished(dayName = "Push day", setsSaved = 3, workoutColor = DayColor.Red), viewModel.uiState.value)
        val workout = repository.workouts.value.single()
        assertEquals(today, workout.date)
        assertEquals("Push day", workout.dayName)
        assertEquals(listOf("Bench press", "Bench press", "Push ups"), workout.sets.map { it.exerciseName })
        assertEquals(listOf(60.0, 60.0, null), workout.sets.map { it.weight })
        assertNull(active.stored)
    }

    @Test
    fun finishedIsClosedWithDoneAndTheSheetGoesDown() {
        val viewModel = started()
        viewModel.onExpandedChange(true)
        viewModel.onFinishEarly()
        // Nothing was done, so finishing saves nothing, but it still ends
        assertIs<WorkoutSheetUiState.Finished>(viewModel.uiState.value)
        viewModel.onFinishedDone()
        assertIs<WorkoutSheetUiState.Idle>(viewModel.uiState.value)
        assertFalse(viewModel.isExpanded.value)
    }

    @Test
    fun instructionsAreOnlyEditedAfterTheEditIconAndSavedWithTheExercise() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = started(repository)
        val initial = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(initial)
        assertFalse(initial.isEditingInstructions)

        viewModel.onEditInstructions()
        viewModel.onNewInstructionChange("Bench at 30 degrees")
        viewModel.onAddInstruction()
        viewModel.onNewInstructionChange("Elbows tucked")
        viewModel.onAddInstruction()
        viewModel.onInstructionChange(0, "Bench at 45 degrees")
        viewModel.onInstructionDelete(1)

        val editing = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(editing)
        assertTrue(editing.isEditingInstructions)
        assertEquals(listOf("Bench at 45 degrees"), editing.instructions)
        assertEquals("", editing.newInstruction)
        assertEquals(listOf("Bench at 45 degrees"), repository.days.value.single().exercises.first().instructions)

        viewModel.onDoneEditingInstructions()
        val done = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(done)
        assertFalse(done.isEditingInstructions)
    }

    @Test
    fun theInstructionsOfAnExerciseAreShownWhenItStarts() {
        val withInstructions = pushDay.copy(
            exercises = pushDay.exercises.map { if (it.id == 1L) it.copy(instructions = listOf("Feet flat")) else it },
        )
        val state = started(FakeGymRepository(listOf(withInstructions))).uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        assertEquals(listOf("Feet flat"), state.instructions)
    }

    @Test
    fun aSetWithoutRepsIsNotSaved() {
        val viewModel = started()
        viewModel.onRepsChange("")
        viewModel.onSaveSet()
        val state = viewModel.uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        assertEquals(1, state.setNumber)
        assertEquals(0, state.setsDone)
    }

    @Test
    fun finishingEarlySavesWhatWasDone() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = started(repository)
        viewModel.onSaveSet()
        viewModel.onFinishEarly()
        assertEquals(1, repository.workouts.value.single().sets.size)
        assertIs<WorkoutSheetUiState.Finished>(viewModel.uiState.value)
    }

    @Test
    fun skippingEverythingSavesNothing() {
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = started(repository)
        viewModel.onSkipExercise()
        viewModel.onSkipExercise()
        assertEquals(emptyList(), repository.workouts.value)
        assertEquals(WorkoutSheetUiState.Finished(dayName = "Push day", setsSaved = 0, workoutColor = DayColor.Red), viewModel.uiState.value)
    }

    @Test
    fun discardingNeedsConfirmationAndThrowsTheWorkoutAway() {
        val active = FakeActiveWorkoutRepository()
        val repository = FakeGymRepository(listOf(pushDay))
        val viewModel = started(repository, active)
        viewModel.onSaveSet()

        viewModel.onDiscardConfirm() // not asked yet: nothing happens
        assertIs<WorkoutSheetUiState.Active>(viewModel.uiState.value)

        viewModel.onDiscard()
        viewModel.onDiscardCancel()
        viewModel.onDiscard()
        viewModel.onDiscardConfirm()

        assertIs<WorkoutSheetUiState.Idle>(viewModel.uiState.value)
        assertNull(active.stored)
        assertEquals(emptyList(), repository.workouts.value)
    }

    private val threeExerciseDay = pushDay.copy(
        exercises = listOf(
            PlannedExercise(id = 1, dayId = 1, name = "Bench press", sets = 1, reps = 8, baselineWeight = 60.0),
            PlannedExercise(id = 2, dayId = 1, name = "Cable flies", sets = 1, reps = 12, baselineWeight = null),
            PlannedExercise(id = 3, dayId = 1, name = "Push ups", sets = 1, reps = 15, baselineWeight = null),
        ),
    )

    private fun startedWithThree(active: FakeActiveWorkoutRepository = FakeActiveWorkoutRepository()) =
        started(FakeGymRepository(listOf(threeExerciseDay)), active)

    private fun WorkoutSheetViewModel.active(): WorkoutSheetUiState.Active {
        val state = uiState.value
        assertIs<WorkoutSheetUiState.Active>(state)
        return state
    }

    @Test
    fun theExercisesOfTheDayAreListedWithWhereTheyStand() {
        val viewModel = startedWithThree()
        viewModel.onSkipExercise()
        assertEquals(
            listOf(
                ExerciseListItem("Bench press", ExerciseListItem.Status.Done),
                ExerciseListItem("Cable flies", ExerciseListItem.Status.Current),
                ExerciseListItem("Push ups", ExerciseListItem.Status.NotStarted),
            ),
            viewModel.active().exercises,
        )
    }

    @Test
    fun jumpingToAnExerciseShowsItAndKeepsTheFirstNotDoneAsUpNext() {
        val viewModel = startedWithThree()
        viewModel.onJumpToExercise(2)
        val state = viewModel.active()
        assertEquals("Push ups", state.exerciseName)
        assertEquals(3, state.exerciseNumber)
        // Bench press is not done, so it is up next, and not the exercise that follows in the plan
        assertEquals("Bench press", state.nextExerciseName)
        assertFalse(state.isShowingExercises)
    }

    @Test
    fun afterFinishingAJumpedToExerciseTheFirstNotDoneComesNext() {
        val viewModel = startedWithThree()
        viewModel.onSkipExercise() // bench press done, cable flies is current
        viewModel.onJumpToExercise(2) // cable machine is busy: push ups first
        assertEquals("Cable flies", viewModel.active().nextExerciseName)

        viewModel.onSaveSet()
        viewModel.onSetDotsAnimated()

        val state = viewModel.active()
        assertEquals("Cable flies", state.exerciseName)
        assertEquals(
            listOf(ExerciseListItem.Status.Done, ExerciseListItem.Status.Current, ExerciseListItem.Status.Done),
            state.exercises.map { it.status },
        )
    }

    @Test
    fun theWorkoutFinishesWhenEveryExerciseIsDoneInAnyOrder() {
        val viewModel = startedWithThree()
        viewModel.onJumpToExercise(2)
        viewModel.onSkipExercise()
        viewModel.onSkipExercise() // bench press
        assertEquals("Cable flies", viewModel.active().exerciseName)
        viewModel.onSkipExercise()
        assertIs<WorkoutSheetUiState.Finished>(viewModel.uiState.value)
    }

    @Test
    fun comingBackToAnExerciseResumesAtItsNextSet() {
        val viewModel = started()
        viewModel.onSaveSet() // set 1 of 2 of bench press
        viewModel.onJumpToExercise(1)
        viewModel.onJumpToExercise(0)
        assertEquals(2, viewModel.active().setNumber)
    }

    @Test
    fun theExerciseListOpensTheSheetAndTheMenuClosesIt() {
        val viewModel = startedWithThree()
        viewModel.onToggleExercises()
        assertTrue(viewModel.active().isShowingExercises)
        assertTrue(viewModel.isExpanded.value)
        viewModel.onToggleExercises()
        assertFalse(viewModel.active().isShowingExercises)
    }

    @Test
    fun theExercisesThatAreDoneAreSavedWithTheWorkout() {
        val active = FakeActiveWorkoutRepository()
        val viewModel = startedWithThree(active)
        viewModel.onJumpToExercise(1)
        viewModel.onSkipExercise()
        assertEquals(listOf(2L), active.stored?.completedExerciseIds)
        assertEquals(0, active.stored?.exerciseIndex)
    }

    @Test
    fun aWorkoutSavedBeforeTheListCountsTheEarlierExercisesAsDone() {
        val active = FakeActiveWorkoutRepository(
            WorkoutProgress(
                dayId = 1,
                dayName = "Push day",
                color = DayColor.Red,
                date = today,
                exerciseIndex = 1,
                setNumber = 1,
                sets = emptyList(),
            ),
        )
        val viewModel = viewModel(FakeGymRepository(listOf(threeExerciseDay)), active)
        assertEquals(
            listOf(ExerciseListItem.Status.Done, ExerciseListItem.Status.Current, ExerciseListItem.Status.NotStarted),
            viewModel.active().exercises.map { it.status },
        )
    }
}
