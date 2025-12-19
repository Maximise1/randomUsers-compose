package com.example.workmate_assignment.data.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.workmate_assignment.data.local.SqlDelightDriverFactory
import com.example.workmate_assignment.data.network.BASE_URL
import com.example.workmate_assignment.data.network.ImageDownloader
import com.example.workmate_assignment.data.network.RandomUserAPI
import com.example.workmate_assignment.data.repository.ImageStorageImpl
import com.example.workmate_assignment.data.repository.UserRepositoryImpl
import com.example.workmate_assignment.domain.repository.ImageStorage
import com.example.workmate_assignment.domain.repository.UserRepository
import com.squareup.moshi.Moshi
import com.workmate_assignment.database.AppDatabase
import databases.UserQueries
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create

val dataModule = module {
    single { SqlDelightDriverFactory(get()).createDriver() }
    single { AppDatabase(get<AndroidSqliteDriver>()) }
    single { get<AppDatabase>().userQueries }
    single<UserRepository> {
        UserRepositoryImpl(
            userQueries = get<UserQueries>(),
            api = get<RandomUserAPI>()
        )
    }
    single<ImageStorage> { ImageStorageImpl(get()) }
}