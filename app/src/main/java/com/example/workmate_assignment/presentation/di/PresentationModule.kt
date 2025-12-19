package com.example.workmate_assignment.presentation.di

import com.example.workmate_assignment.domain.usecase.UserUseCases
import com.example.workmate_assignment.presentation.navigation.Destination
import com.example.workmate_assignment.presentation.navigation.Navigator
import com.example.workmate_assignment.presentation.viewmodels.CreateUserViewModel
import com.example.workmate_assignment.presentation.viewmodels.ListUsersViewModel
import com.example.workmate_assignment.presentation.viewmodels.ShowUserViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { CreateUserViewModel(get<UserUseCases>()) }
    viewModel { ListUsersViewModel(get<UserUseCases>()) }
    viewModel { ShowUserViewModel(get<UserUseCases>()) }
    single { Navigator(Destination.CreateUser) }
}