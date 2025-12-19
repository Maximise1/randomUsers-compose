package com.example.workmate_assignment.presentation.navigation

import com.example.workmate_assignment.domain.model.User

sealed interface Destination {
    data object ListUsers : Destination
    data object CreateUser : Destination
    data class ShowUser(val user: User) : Destination
}