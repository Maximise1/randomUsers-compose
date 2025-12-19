package com.example.workmate_assignment.data.network

import com.example.workmate_assignment.data.network.dtos.RandomUserResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

const val BASE_URL = "https://randomuser.me/"

interface RandomUserAPI {
    @GET("api/")
    suspend fun createUser(
        @Query("gender") gender: String?,
        @Query("nat") nationality: String?,
        @Query("results") results: Int = 1
    ): RandomUserResponseDto
}