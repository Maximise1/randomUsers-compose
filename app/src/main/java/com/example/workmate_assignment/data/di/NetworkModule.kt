package com.example.workmate_assignment.data.di

import com.example.workmate_assignment.data.network.BASE_URL
import com.example.workmate_assignment.data.network.ImageDownloader
import com.example.workmate_assignment.data.network.RandomUserAPI
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.moshi.MoshiConverterFactory

val networkModule = module {
    single {
        Moshi.Builder().build()
    }
    single<OkHttpClient> {
        provideOkHttp()
    }
    single<Converter.Factory> { GsonConverterFactory.create() }
    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(get())
            .build()
    }
    single<RandomUserAPI> { get<Retrofit>().create(RandomUserAPI::class.java) }
    single { ImageDownloader(get()) }
}

fun provideOkHttp(): OkHttpClient {
    val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }
    return OkHttpClient.Builder()
        .addInterceptor(logger)
        .build()
}