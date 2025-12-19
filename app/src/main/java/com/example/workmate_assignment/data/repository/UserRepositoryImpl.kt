package com.example.workmate_assignment.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.workmate_assignment.data.events.CreateUserProgress
import com.example.workmate_assignment.data.network.ImageDownloader
import com.example.workmate_assignment.data.network.RandomUserAPI
import com.example.workmate_assignment.data.network.dtos.UserDto
import com.example.workmate_assignment.data.network.dtos.toDomainDetails
import com.example.workmate_assignment.data.network.dtos.toEntity
import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.model.UserDetails
import com.example.workmate_assignment.domain.repository.ImageStorage
import com.example.workmate_assignment.domain.repository.UserRepository
import databases.UserQueries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope.coroutineContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.coroutineContext
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.coroutineContext

class UserRepositoryImpl(
    private val userQueries: UserQueries,
    private val api: RandomUserAPI
) : UserRepository {
    override suspend fun getAllUsersFlow(): Flow<List<User>> =
        userQueries.getAllUsers()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun createUser(
        gender: String?,
        nationality: String?,
        n: Int
    ): List<UserDto>
        = api.createUser(
            gender,
            nationality,
            n
        ).results

    override suspend fun insertUser(
        entity: databases.User
    ) {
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
    }

    override suspend fun deleteUser(id: String) {
        userQueries.deleteUserById(id)
    }

    override suspend fun getUserDetails(id: String): UserDetails? {
        val entity = userQueries.getUserById(id).executeAsOneOrNull()
        return entity?.toDetails()
    }
}

fun databases.User.toDetails(): UserDetails {
    return UserDetails(
        uuid = uuid,
        gender = gender,
        title = title,
        firstName = firstName,
        lastName = lastName,
        streetNumber = streetNumber,
        streetName = streetName,
        city = city,
        state = state,
        country = country,
        postcode = postcode,
        latitude = latitude,
        longitude = longitude,
        timezoneOffset = timezoneOffset,
        timezoneDescription = timezoneDescription,
        email = email,
        phone = phone,
        cell = cell,
        username = username,
        password = password,
        salt = salt,
        md5 = md5,
        sha1 = sha1,
        sha256 = sha256,
        dobDate = dobDate,
        dobAge = dobAge,
        registeredDate = registeredDate,
        registeredAge = registeredAge,
        idName = idName,
        idValue = idValue,
        pictureLarge = pictureLarge,
        pictureMedium = pictureMedium,
        pictureThumbnail = pictureThumbnail,
        nat = nat
    )
}

fun databases.User.toDomain(): User {
    return User(
        id = uuid,
        fullName = "$firstName $lastName",
        thumbnailUri = pictureThumbnail,
        largeUri = pictureLarge,
        phone = phone,
        dobAge = dobAge,
        dobDate = dobDate,
        nat = nat,
        gender = gender,
        title = title
    )
}

