package com.example.workmate_assignment.data.repository

import android.content.Context
import com.example.workmate_assignment.domain.repository.ImageStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ImageStorageImpl(
    private val context: Context
) : ImageStorage {
    override suspend fun saveImage(
        bytes: ByteArray,
        extension: String
    ): String {
        val dir = File(context.filesDir, "images")
        if (!dir.exists()) dir.mkdirs()

        val file = File(dir, "${UUID.randomUUID()}.$extension")
        file.outputStream().use { it.write(bytes) }

        return file.absolutePath
    }

    override suspend fun deleteImage(path: String) {
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            } else {
                println("Warning: Attempted to delete non-existing file $path")
                return@withContext
            }
        }
    }
}