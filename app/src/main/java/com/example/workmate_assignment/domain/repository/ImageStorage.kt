package com.example.workmate_assignment.domain.repository

interface ImageStorage {
    suspend fun saveImage(
        bytes: ByteArray,
        extension: String
    ): String

    suspend fun deleteImage(
        path: String
    )
}