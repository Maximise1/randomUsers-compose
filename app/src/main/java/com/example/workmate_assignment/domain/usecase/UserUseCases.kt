package com.example.workmate_assignment.domain.usecase

import com.example.workmate_assignment.data.events.CreateUserProgress
import com.example.workmate_assignment.data.network.ImageDownloader
import com.example.workmate_assignment.data.network.dtos.toDomainDetails
import com.example.workmate_assignment.data.network.dtos.toEntity
import com.example.workmate_assignment.domain.repository.ImageStorage
import com.example.workmate_assignment.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Так как use-cases всего 4 я не стал выносить каждое в отдельный класс
 * (код и так читаем, файл небольшой, отсутствует boilerplate)
 */
class UserUseCases(
    private val repository: UserRepository,
    private val imageStorage: ImageStorage,
    private val imageDownloader: ImageDownloader
) {
    suspend fun getAllUsers() = repository.getAllUsersFlow()

    suspend fun createUser(
        gender: String?,
        nationality: String?,
        n: Int = 1
    ) = flow {
        try {
            //delay(1000)
            emit(
                CreateUserProgress.Step(
                    "Generating users...",
                    10
                )
            )
            val dtos = repository.createUser(
                gender,
                nationality,
                n
            )

            //delay(1000)
            emit(
                CreateUserProgress.Step(
                    "Generating large avatars...",
                    30
                )
            )
            val largePaths = coroutineScope {
                dtos.map { dto ->
                    async(Dispatchers.IO) {
                        imageStorage.saveImage(
                            imageDownloader.download(dto.picture.large),
                            "jpg"
                        )
                    }
                }.awaitAll()
            }

            //delay(1000)
            emit(
                CreateUserProgress.Step(
                    "Generating medium avatars...",
                    45
                )
            )
            val mediumPaths = coroutineScope {
                dtos.map { dto ->
                    async(Dispatchers.IO) {
                        imageStorage.saveImage(
                            imageDownloader.download(dto.picture.medium),
                            "jpg"
                        )
                    }
                }.awaitAll()
            }

            //delay(1000)
            emit(
                CreateUserProgress.Step(
                    "Generating small avatars...",
                    60
                )
            )
            val thumbnailPaths = coroutineScope {
                dtos.map { dto ->
                    async(Dispatchers.IO) {
                        imageStorage.saveImage(
                            imageDownloader.download(dto.picture.thumbnail),
                            "jpg"
                        )
                    }
                }.awaitAll()
            }

            //delay(1000)
            emit(
                CreateUserProgress.Step(
                    "Saving new users...",
                    80
                )
            )
            val entities = dtos.mapIndexed { index, dto ->
                dto.toEntity(
                    largePath = largePaths[index],
                    mediumPath = mediumPaths[index],
                    thumbPath = thumbnailPaths[index]
                )
            }

            entities.forEach { entity ->
                repository.insertUser(entity)
            }

            //delay(1000)
            emit(
                CreateUserProgress.Success(
                    dtos.mapIndexed { index, dto ->
                        dto.toDomainDetails(
                            largePath = largePaths[index],
                            mediumPath = mediumPaths[index],
                            thumbPath = thumbnailPaths[index]
                        )
                    }
                )
            )
        } catch (e: Exception) {
            val message = when (e) {
                is UnknownHostException -> "No internet connection."
                is SocketTimeoutException -> "Server timeout."
                else -> "Unexpected error."
            }

            emit(CreateUserProgress.Error(message))
        }
    }

    suspend fun getUserDetails(id: String) =
        repository.getUserDetails(id)

    suspend fun deleteUser(id: String) {
        val user = repository.getUserDetails(id)

        if (user != null) {
            imageStorage.deleteImage(user.pictureLarge)
            imageStorage.deleteImage(user.pictureMedium)
            imageStorage.deleteImage(user.pictureThumbnail)
        }

        repository.deleteUser(id)
    }
}