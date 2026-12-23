package com.lukeneedham.gym

import com.lukeneedham.gym.ui.editday.EditDayViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class EditDayViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun aNewWorkoutIsNotStoredWithoutAName() {
        val repository = FakeGymRepository()
        EditDayViewModel(dayId = EditDayViewModel.newDayId, repository = repository)
        assertEquals(emptyList(), repository.days.value)
    }

    @Test
    fun typingTheNameStoresTheNewWorkoutOnce() {
        val repository = FakeGymRepository()
        val viewModel = EditDayViewModel(dayId = EditDayViewModel.newDayId, repository = repository)

        viewModel.onNameChange("Leg")
        viewModel.onNameChange("Legs")

        assertEquals(listOf("Legs"), repository.days.value.map { it.name })
    }
}
