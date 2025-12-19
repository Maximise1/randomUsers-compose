package com.example.workmate_assignment

import com.example.workmate_assignment.data.events.CreateUserProgress
import com.example.workmate_assignment.domain.model.UserDetails
import com.example.workmate_assignment.domain.usecase.UserUseCases
import com.example.workmate_assignment.presentation.viewmodels.CreateUserViewModel
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import kotlin.test.assertEquals

class CreateUserViewModelTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    val coroutineRule = MainDispatcherRule()

    private val userUseCases = mockk<UserUseCases>()
    private lateinit var viewModel: CreateUserViewModel

    @Before
    fun setup() {
        viewModel = CreateUserViewModel(userUseCases)
    }

    // testing that selectNationality updates uiState
    @Test
    fun selectNationalityTest() = runTest {
        viewModel.selectNationality("US")
        assertEquals("US", viewModel.uiState.value.nationality)
    }

    // testing that selectGender updates uiState
    @Test
    fun selectGenderTest() = runTest {
        viewModel.selectGender("female")
        assertEquals("female", viewModel.uiState.value.gender)
    }

    // testing that setN updates uiState
    @Test
    fun setNTest() = runTest {
        viewModel.setN(5)
        assertEquals(5, viewModel.uiState.value.n)
    }

    // testing that onNavigationHandled resets navigateToNextScreen
    @Test
    fun onNavigationHandledTest() = runTest {
        viewModel.selectNationality("US")
        viewModel.onNavigationHandled()
        assertFalse(viewModel.uiState.value.navigateToNextScreen)
    }

    // testing that onErrorHandled resets isError
    @Test
    fun onErrorHandledTest() = runTest {
        viewModel.onErrorHandled()
        assertFalse(viewModel.uiState.value.isError)
    }

    // testing that createUser emits Step and Success
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun createUserTest() = runTest {
        val userDetails = listOf(mockk<UserDetails>())
        coEvery { userUseCases.createUser(any(), any(), any()) } returns flow {
            emit(CreateUserProgress.Step("Loading", 10))
            emit(CreateUserProgress.Success(userDetails))
        }

        viewModel.createUser()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.loading)
        assertTrue(state.navigateToNextScreen)
        assertEquals("Loading", state.progressMessage)
    }

    // testing that createUser emits Error
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun createUserErrorTest() = runTest {
        coEvery { userUseCases.createUser(any(), any(), any()) } returns flow {
            emit(CreateUserProgress.Error("Network error"))
        }

        viewModel.createUser()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.loading)
        assertTrue(state.isError)
        assertEquals("Network error", state.progressMessage)
    }
}

@ExperimentalCoroutinesApi
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}