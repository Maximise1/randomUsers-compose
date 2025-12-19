package com.example.workmate_assignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_assignment.data.events.CreateUserProgress
import com.example.workmate_assignment.domain.usecase.UserUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CreateUserViewModel(
    private val userUseCases: UserUseCases
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateUserUiState())
    val uiState: StateFlow<CreateUserUiState> = _uiState.asStateFlow()

    fun selectNationality(code: String) {
        _uiState.update {
            it.copy(
                nationality = code
            )
        }
    }

    fun selectGender(gender: String) {
        _uiState.update {
            it.copy(
                gender = gender
            )
        }
    }

    fun setN(n: Int) {
        _uiState.update {
            it.copy(
                n = n
            )
        }
    }

    fun createUser() {
        viewModelScope.launch {
            userUseCases.createUser(
                gender = _uiState.value.gender,
                nationality = _uiState.value.nationality,
                n = _uiState.value.n
            ).collect { progress ->

                when (progress) {
                    is CreateUserProgress.Step -> {
                        _uiState.update {
                            it.copy(
                                loading = true,
                                progressMessage = progress.message,
                                progressPercent = progress.percentage
                            )
                        }
                    }

                    is CreateUserProgress.Success -> {
                        _uiState.update {
                            it.copy(
                                loading = false,
                                navigateToNextScreen = true
                            )
                        }
                    }

                    is CreateUserProgress.Error -> {
                        _uiState.update {
                            it.copy(
                                loading = false,
                                isError = true,
                                progressMessage = progress.error,
                            )
                        }
                    }
                }
            }
        }
    }

    fun onNavigationHandled() {
        _uiState.update {
            it.copy(
                navigateToNextScreen = false
            )
        }
    }

    fun onErrorHandled() {
        _uiState.update {
            it.copy(
                isError = false
            )
        }
    }
}

data class CreateUserUiState(
    val nationality: String = "AU",
    val n: Int = 1,
    val gender: String = "male",
    val loading: Boolean = false,
    val progressMessage: String? = null,
    val progressPercent: Int = 0,
    val isError: Boolean = false,
    val navigateToNextScreen: Boolean = false
)