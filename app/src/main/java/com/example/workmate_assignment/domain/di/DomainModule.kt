package com.example.workmate_assignment.domain.di

import com.example.workmate_assignment.data.network.ImageDownloader
import com.example.workmate_assignment.domain.repository.ImageStorage
import com.example.workmate_assignment.domain.repository.UserRepository
import com.example.workmate_assignment.domain.usecase.UserUseCases
import org.koin.dsl.module

val domainModule = module {
    single { UserUseCases(
        repository = get<UserRepository>(),
        imageStorage = get<ImageStorage>(),
        imageDownloader = get<ImageDownloader>()
    ) }
}