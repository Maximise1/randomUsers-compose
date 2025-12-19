package com.example.workmate_assignment

import com.example.workmate_assignment.data.network.RandomUserAPI
import com.example.workmate_assignment.data.network.dtos.CoordinatesDto
import com.example.workmate_assignment.data.network.dtos.DobDto
import com.example.workmate_assignment.data.network.dtos.IdDto
import com.example.workmate_assignment.data.network.dtos.LocationDto
import com.example.workmate_assignment.data.network.dtos.LoginDto
import com.example.workmate_assignment.data.network.dtos.NameDto
import com.example.workmate_assignment.data.network.dtos.PictureDto
import com.example.workmate_assignment.data.network.dtos.RandomUserResponseDto
import com.example.workmate_assignment.data.network.dtos.RegisteredDto
import com.example.workmate_assignment.data.network.dtos.StreetDto
import com.example.workmate_assignment.data.network.dtos.TimezoneDto
import com.example.workmate_assignment.data.network.dtos.UserDto
import com.example.workmate_assignment.data.repository.UserRepositoryImpl
import databases.UserQueries
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class UserRepositoryImplTest {

    private lateinit var repo: UserRepositoryImpl
    private lateinit var userQueries: UserQueries
    private lateinit var api: RandomUserAPI

    @Before
    fun setUp() {
        userQueries = mockk(relaxed = true)
        api = mockk()
        repo = UserRepositoryImpl(userQueries, api)
    }

    private fun fakeDto(): UserDto = UserDto(
        gender = "female",
        name = NameDto(
            title = "1",
            first = "2",
            last = "3"
        ),
        location = LocationDto(
            street = StreetDto(
                number = 1,
                name = ""
            ),
            city = "",
            state = "",
            country = "",
            postcode = "",
            coordinates = CoordinatesDto(
                latitude = "",
                longitude = ""
            ),
            timezone = TimezoneDto(
                offset = "",
                description = ""
            )
        ),
        email = "",
        login = LoginDto(
            uuid = "123",
            username = "",
            password = "",
            salt = "",
            md5 = "",
            sha1 = "",
            sha256 = ""
        ),
        dob = DobDto(
            date = "",
            age = 10
        ),
        registered = RegisteredDto(
            date = "",
            age = 10
        ),
        phone = "",
        cell = "",
        id = IdDto(
            name = "",
            value = "123"
        ),
        picture = PictureDto(
            large = "large.jpg",
            medium = "medium.jpg",
            thumbnail = "small.jpg",
        ),
        nat = "US"
    )

    // createUser forwards args to API and returns result
    @Test
    fun createUserTest() = runTest {

        val dto = fakeDto()

        val response = RandomUserResponseDto(results = listOf(dto))

        coEvery { api.createUser("female", "US", 1) } returns response

        val result = repo.createUser("female", "US", 1)

        assertEquals(1, result.size)
        assertEquals("female", result[0].gender)

        coVerify { api.createUser("female", "US", 1) }
    }
}