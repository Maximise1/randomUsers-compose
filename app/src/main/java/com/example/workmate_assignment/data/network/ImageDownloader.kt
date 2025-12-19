package com.example.workmate_assignment.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class ImageDownloader(
    private val client: OkHttpClient
) {
    suspend fun download(url: String): ByteArray {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            response.body?.bytes() ?: throw IllegalStateException("Empty response body")
        }
    }
}