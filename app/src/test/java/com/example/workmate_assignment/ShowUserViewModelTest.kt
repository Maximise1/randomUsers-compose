package com.example.workmate_assignment

import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.model.UserDetails
import com.example.workmate_assignment.domain.usecase.UserUseCases
import com.example.workmate_assignment.presentation.viewmodels.ShowUserViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@ExperimentalCoroutinesApi
class ShowUserViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val userUseCases = mockk<UserUseCases>()
    private lateinit var viewModel: ShowUserViewModel

    @Before
    fun setup() {
        viewModel = ShowUserViewModel(userUseCases)
    }

    // testing that selectUser with null sets user to null
    @Test
    fun selectUserNullTest() = runTest {
        viewModel.selectUser(null)
        val state = viewModel.uiState.value
        assertNull(state.user)
    }

    // testing that selectUser with new ID calls getUserDetails
    @Test
    fun selectUserCallTest() = runTest {
        val user = User(
            id = "123",
            fullName = "Alice Smith",
            thumbnailUri = "",
            largeUri = "",
            phone = "",
            dobAge = 10,
            dobDate = "",
            nat = "",
            gender = "",
            title = ""
        )

        coEvery { userUseCases.getUserDetails("123") } returns UserDetails(
            uuid = "123",
            firstName = "Alice",
            lastName = "Smith",
            gender = "",
            title = "",
            streetNumber = 10,
            streetName = "",
            city = "",
            state = "",
            country = "",
            postcode = "",
            latitude = "",
            longitude = "",
            timezoneOffset = "",
            timezoneDescription = "",
            email = "",
            phone = "",
            cell = "",
            username = "",
            password = "",
            salt = "",
            md5 = "",
            sha1 = "",
            sha256 = "",
            dobDate = "",
            dobAge = 10,
            registeredDate = "",
            registeredAge = 10,
            idName = "",
            idValue = "",
            pictureLarge = "",
            pictureMedium = "",
            pictureThumbnail = "",
            nat = "",
        )

        viewModel.selectUser(user)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.user)
        assertEquals("Alice", state.user?.firstName)

        coVerify(exactly = 1) { userUseCases.getUserDetails("123") }
    }

    // testing that getUserDetails with non-existent user sets errorNoUser
    @Test
    fun getUserDetailsTest() = runTest {
        coEvery { userUseCases.getUserDetails("nonexistent") } returns null

        viewModel.getUserDetails("nonexistent")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.errorNoUser)
        assertNull(state.user)
    }
}