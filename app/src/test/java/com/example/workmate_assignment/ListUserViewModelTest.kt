package com.example.workmate_assignment

import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.usecase.UserUseCases
import com.example.workmate_assignment.presentation.viewmodels.ListUsersViewModel
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class ListUsersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val userUseCases = mockk<UserUseCases>()
    private lateinit var viewModel: ListUsersViewModel

    @Before
    fun setup() {
        val testUsers = listOf(
            User(
                id = "1",
                fullName = "Alice Richardson",
                thumbnailUri = "",
                largeUri = "",
                phone = "",
                dobAge = 10,
                dobDate = "",
                nat = "",
                gender = "",
                title = ""
            ),
            User(
                id = "2",
                fullName = "Bob Robs",
                thumbnailUri = "",
                largeUri = "",
                phone = "",
                dobAge = 10,
                dobDate = "",
                nat = "",
                gender = "",
                title = ""
            )
        )
        coEvery { userUseCases.getAllUsers() } returns flow { emit(testUsers) }

        viewModel = ListUsersViewModel(userUseCases)
    }

    // testing that uiState collects users from use case
    @Test
    fun uiStateTest() = runTest {
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.users.size)
        assertEquals("Alice Richardson", state.users[0].fullName)
        assertEquals("Bob Robs", state.users[1].fullName)
    }

    // testing taht deleteUser calls use case
    @Test
    fun deleteUserTest() = runTest {
        coEvery { userUseCases.deleteUser("1") } just Runs

        viewModel.deleteUser("1")

        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { userUseCases.deleteUser("1") }
    }
}
