package com.example.workmate_assignment.domain.repository

import com.example.workmate_assignment.data.events.CreateUserProgress
import com.example.workmate_assignment.data.network.dtos.UserDto
import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.model.UserDetails
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getAllUsersFlow(): Flow<List<User>>

    suspend fun createUser(
        gender: String?,
        nationality: String?,
        n: Int
    ): List<UserDto>

    suspend fun insertUser(
        entity: databases.User
    )

    suspend fun deleteUser(id: String)

    suspend fun getUserDetails(id: String): UserDetails?
}