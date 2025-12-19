package com.example.workmate_assignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.model.UserDetails
import com.example.workmate_assignment.domain.usecase.UserUseCases
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShowUserViewModel(
    private val userUseCases: UserUseCases
) : ViewModel() {
    private val _uiState = MutableStateFlow(ShowUserUiState())
    val uiState: StateFlow<ShowUserUiState> = _uiState.asStateFlow()

    fun selectUser(user: User?) {
        if (user == null) {
            _uiState.update {
                it.copy(
                    user = null,
                )
            }
        } else if (user.id != _uiState.value.user?.uuid) {
            getUserDetails(user.id)
        }
    }

    fun onErrorHandled() {
        _uiState.update {
            it.copy(
                errorNoUser = false
            )
        }
    }

    fun getUserDetails(id: String) {
        viewModelScope.launch {
            val userDetails = userUseCases.getUserDetails(id)
            if (userDetails != null) {
                _uiState.update {
                    it.copy(
                        user = userDetails
                    )
                }
            } else {
                println("Warning: Accessed non-existent user with id $id")
                _uiState.update {
                    it.copy(
                        errorNoUser = true
                    )
                }
            }
        }
    }
}

data class ShowUserUiState(
    val user: UserDetails? = null,
    val errorNoUser: Boolean = false
)