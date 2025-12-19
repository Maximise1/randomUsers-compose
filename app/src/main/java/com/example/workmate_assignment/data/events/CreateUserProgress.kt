package com.example.workmate_assignment.data.events

import com.example.workmate_assignment.domain.model.UserDetails

sealed interface CreateUserProgress {
    data class Step(
        val message: String,
        val percentage: Int
    ) : CreateUserProgress
    data class Success(val user: List<UserDetails>) : CreateUserProgress
    data class Error(val error: String) : CreateUserProgress
}