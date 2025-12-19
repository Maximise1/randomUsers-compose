package com.example.workmate_assignment

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.workmate_assignment.data.network.RandomUserAPI
import com.example.workmate_assignment.data.repository.UserRepositoryImpl
import com.workmate_assignment.database.AppDatabase
import databases.UserQueries
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock

@RunWith(AndroidJUnit4::class)
class UserRepositoryImplTest {

    private lateinit var driver: AndroidSqliteDriver
    private lateinit var db: AppDatabase
    private lateinit var dao: UserQueries
    private lateinit var repo: UserRepositoryImpl
    private lateinit var userQueries: UserQueries


    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        driver = AndroidSqliteDriver(AppDatabase.Schema, context, "test.db")
        db = AppDatabase(driver)
        dao = db.userQueries
        userQueries = db.userQueries

        val api: RandomUserAPI = mock()

        repo = UserRepositoryImpl(dao, api)
    }

    @After
    fun tearDown() {
        driver.close()
    }

    // testing that getAllUsersFlow returns all inserted users
    // Тест находится тут, так как чтобы получить AndroidSqliteDriver необходим контекст приложения
    @Test
    fun getAllUsersFlowTest() = runTest {
        dao.insertUser(
            uuid = "u1",
            gender = "male",
            title = "Mr",
            firstName = "John",
            lastName = "Doe",
            streetNumber = 1,
            streetName = "Main St",
            city = "NYC",
            state = "NY",
            country = "USA",
            postcode = "10000",
            latitude = "",
            longitude = "",
            timezoneOffset = "+0:00",
            timezoneDescription = "UTC",
            email = "j@d.com",
            phone = "123",
            cell = "456",
            username = "john",
            password = "pass",
            salt = "salt",
            md5 = "md",
            sha1 = "sha1",
            sha256 = "sha256",
            dobDate = "1990-01-01",
            dobAge = 34,
            registeredDate = "2020-01-01",
            registeredAge = 4,
            idName = "SSN",
            idValue = "0000",
            pictureLarge = "L",
            pictureMedium = "M",
            pictureThumbnail = "T",
            nat = "US"
        )

        val result = repo.getAllUsersFlow().first()

        assertEquals(1, result.size)
        assertEquals("John Doe", result[0].fullName)
    }

    // test insertUser calls SQLDelight insert with correct values
    @Test
    fun insertUserTest() = runTest {
        val entity = databases.User(
            uuid = "55",
            gender = "male",
            title = "Mr",
            firstName = "Bob",
            lastName = "Smith",
            streetNumber = 10,
            streetName = "Main",
            city = "NY",
            state = "NY",
            country = "USA",
            postcode = "10001",
            latitude = "0",
            longitude = "0",
            timezoneOffset = "-3:00",
            timezoneDescription = "Test",
            email = "a@b.com",
            phone = "123",
            cell = "456",
            username = "bob",
            password = "pass",
            salt = "salt",
            md5 = "md5",
            sha1 = "sha1",
            sha256 = "sha256",
            dobDate = "2020",
            dobAge = 20,
            registeredDate = "2020",
            registeredAge = 5,
            idName = "SSN",
            idValue = "1122",
            pictureLarge = "L",
            pictureMedium = "M",
            pictureThumbnail = "T",
            nat = "US"
        )

        repo.insertUser(entity)

        val savedUser = userQueries.getUserById(entity.uuid).executeAsOneOrNull()
        assertNotNull(savedUser)
        assertEquals("Bob", savedUser?.firstName)
        assertEquals("Smith", savedUser?.lastName)
        assertEquals("NY", savedUser?.city)
        assertEquals("US", savedUser?.nat)
    }

    // testing that deleteUser calls SQLDelight delete by id
    @Test
    fun deleteUserTest() = runTest {
        val entity = databases.User(
            uuid = "123",
            gender = "male",
            title = "Mr",
            firstName = "Bob",
            lastName = "Smith",
            streetNumber = 10,
            streetName = "Main",
            city = "NY",
            state = "NY",
            country = "USA",
            postcode = "10001",
            latitude = "0",
            longitude = "0",
            timezoneOffset = "-3:00",
            timezoneDescription = "Test",
            email = "a@b.com",
            phone = "123",
            cell = "456",
            username = "bob",
            password = "pass",
            salt = "salt",
            md5 = "md5",
            sha1 = "sha1",
            sha256 = "sha256",
            dobDate = "2020",
            dobAge = 20,
            registeredDate = "2020",
            registeredAge = 5,
            idName = "SSN",
            idValue = "1122",
            pictureLarge = "L",
            pictureMedium = "M",
            pictureThumbnail = "T",
            nat = "US"
        )

        repo.insertUser(entity)

        repo.deleteUser("123")

        assertEquals(true,
            userQueries.getUserById("123").executeAsOneOrNull() == null)
    }

    // testing that getUserDetails returns mapped details entity
    @Test
    fun getUserDetailsTest() = runTest {
        val entity = databases.User(
            uuid = "1234",
            gender = "male",
            title = "Mr",
            firstName = "Bob",
            lastName = "Smith",
            streetNumber = 10,
            streetName = "Main",
            city = "NY",
            state = "NY",
            country = "USA",
            postcode = "10001",
            latitude = "0",
            longitude = "0",
            timezoneOffset = "-3:00",
            timezoneDescription = "Test",
            email = "a@b.com",
            phone = "123",
            cell = "456",
            username = "bob",
            password = "pass",
            salt = "salt",
            md5 = "md5",
            sha1 = "sha1",
            sha256 = "sha256",
            dobDate = "2020",
            dobAge = 20,
            registeredDate = "2020",
            registeredAge = 5,
            idName = "SSN",
            idValue = "1122",
            pictureLarge = "L",
            pictureMedium = "M",
            pictureThumbnail = "T",
            nat = "US"
        )

        userQueries.insertUser(
            uuid = entity.uuid,
            gender = entity.gender,
            title = entity.title,
            firstName = entity.firstName,
            lastName = entity.lastName,
            streetNumber = entity.streetNumber,
            streetName = entity.streetName,
            city = entity.city,
            state = entity.state,
            country = entity.country,
            postcode = entity.postcode,
            latitude = entity.latitude,
            longitude = entity.longitude,
            timezoneOffset = entity.timezoneOffset,
            timezoneDescription = entity.timezoneDescription,
            email = entity.email,
            phone = entity.phone,
            cell = entity.cell,
            username = entity.username,
            password = entity.password,
            salt = entity.salt,
            md5 = entity.md5,
            sha1 = entity.sha1,
            sha256 = entity.sha256,
            dobDate = entity.dobDate,
            dobAge = entity.dobAge,
            registeredDate = entity.registeredDate,
            registeredAge = entity.registeredAge,
            idName = entity.idName,
            idValue = entity.idValue,
            pictureLarge = entity.pictureLarge,
            pictureMedium = entity.pictureMedium,
            pictureThumbnail = entity.pictureThumbnail,
            nat = entity.nat
        )

        val result = repo.getUserDetails("1234")

        assertNotNull(result)
        assertEquals("1234", result?.uuid)
        assertEquals("Bob", result?.firstName)
        assertEquals("Smith", result?.lastName)
        assertEquals("NY", result?.city)
        assertEquals("US", result?.nat)
    }
}