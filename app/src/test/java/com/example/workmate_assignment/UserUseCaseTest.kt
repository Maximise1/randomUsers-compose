package com.example.workmate_assignment

import com.example.workmate_assignment.data.events.CreateUserProgress
import com.example.workmate_assignment.data.network.ImageDownloader
import com.example.workmate_assignment.data.network.dtos.CoordinatesDto
import com.example.workmate_assignment.data.network.dtos.DobDto
import com.example.workmate_assignment.data.network.dtos.IdDto
import com.example.workmate_assignment.data.network.dtos.LocationDto
import com.example.workmate_assignment.data.network.dtos.LoginDto
import com.example.workmate_assignment.data.network.dtos.NameDto
import com.example.workmate_assignment.data.network.dtos.PictureDto
import com.example.workmate_assignment.data.network.dtos.RegisteredDto
import com.example.workmate_assignment.data.network.dtos.StreetDto
import com.example.workmate_assignment.data.network.dtos.TimezoneDto
import com.example.workmate_assignment.data.network.dtos.UserDto
import com.example.workmate_assignment.domain.model.UserDetails
import com.example.workmate_assignment.domain.repository.ImageStorage
import com.example.workmate_assignment.domain.repository.UserRepository
import com.example.workmate_assignment.domain.usecase.UserUseCases
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException

class UserUseCaseTest {
    private val repo = mockk<UserRepository>()
    private val downloader = mockk<ImageDownloader>()
    private val storage = mockk<ImageStorage>()

    private lateinit var useCases: UserUseCases

    @Before
    fun setup() {
        useCases = UserUseCases(
            repo,
            storage,
            downloader
        )
    }

    // getUserDetails returns repository value
    @Test
    fun testGetUserDetailsUseCase() = runTest {
        val details = UserDetails(
            uuid = "123",
            gender = "male",
            title = "1",
            firstName = "2",
            lastName = "3",
            streetNumber = 123L,
            streetName = "Street",
            city = "City",
            state = "State",
            country = "Country",
            postcode = "Postcode",
            latitude = "latiltude",
            longitude = "longitude",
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
            registeredAge = 10L,
            idName = "",
            idValue = "",
            pictureLarge = "",
            pictureMedium = "",
            pictureThumbnail = "",
            nat = ""
        )
        coEvery { repo.getUserDetails("123") } returns details

        val result = useCases.getUserDetails("123")

        assertEquals(details, result)
        coVerify { repo.getUserDetails("123") }
    }

    // deleteUser deletes images before deleting user
    @Test
    fun testDeleteUserUseCase() {
        val details = UserDetails(
            uuid = "123",
            gender = "male",
            title = "1",
            firstName = "2",
            lastName = "3",
            streetNumber = 123L,
            streetName = "Street",
            city = "City",
            state = "State",
            country = "Country",
            postcode = "Postcode",
            latitude = "latiltude",
            longitude = "longitude",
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
            registeredAge = 10L,
            idName = "",
            idValue = "",
            pictureLarge = "large.jpg",
            pictureMedium = "medium.jpg",
            pictureThumbnail = "small.jpg",
            nat = ""
        )

        coEvery { repo.getUserDetails("123") } returns details
        coEvery { storage.deleteImage(any()) } just runs
        coEvery { repo.deleteUser("123") } just runs

        runBlocking {
            useCases.deleteUser("123")
        }

        coVerifyOrder {
            repo.getUserDetails("123")
            storage.deleteImage("large.jpg")
            storage.deleteImage("medium.jpg")
            storage.deleteImage("small.jpg")
            repo.deleteUser("123")
        }
    }

    private fun fakeDto(): UserDto = UserDto(
        gender = "male",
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
        nat = ""
    )

    // createUser emits progress and saves images
    @Test
    fun createUserUseCaseTest1() = runTest {
        val dtos = listOf(fakeDto(), fakeDto())
        coEvery { repo.createUser(any(), any(), any()) } returns dtos

        coEvery { downloader.download(any()) } returns ByteArray(5)
        coEvery { storage.saveImage(any(), any()) } returnsMany listOf(
            "large1.jpg", "large2.jpg",
            "medium1.jpg", "medium2.jpg",
            "thumb1.jpg", "thumb2.jpg"
        )

        coEvery { repo.insertUser(any()) } just runs

        val emissions = mutableListOf<CreateUserProgress>()
        useCases.createUser("male", "US", 2)
            .toList(emissions)

        assert(emissions[0] is CreateUserProgress.Step)
        assert(emissions[1] is CreateUserProgress.Step)
        assert(emissions[2] is CreateUserProgress.Step)
        assert(emissions[3] is CreateUserProgress.Step)
        assert(emissions[4] is CreateUserProgress.Step)
        assert(emissions[5] is CreateUserProgress.Success)

        coVerify { repo.createUser("male", "US", 2) }
        coVerify(exactly = 6) { storage.saveImage(any(), any()) }
        coVerify(exactly = 2) { repo.insertUser(any()) }
    }

    // createUser emits Error on network failure
    @Test
    fun createUserUseCaseTest2() = runTest {
        coEvery { repo.createUser(
            any(),
            any(),
            any())
        } throws UnknownHostException()

        val result = useCases.createUser(null, null).last()

        assert(result is CreateUserProgress.Error)
        assertEquals(
            "No internet connection.",
            (result as CreateUserProgress.Error).error
        )
    }
}