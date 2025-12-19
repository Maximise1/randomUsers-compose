package com.example.workmate_assignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.usecase.UserUseCases
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ListUsersViewModel(
    private val userUseCases: UserUseCases
) : ViewModel() {
    private val _uiState = MutableStateFlow(ListUsersUiState())
    val uiState: StateFlow<ListUsersUiState> = _uiState.asStateFlow()
    /* val users = _uiState.onStart {
        viewModelScope.launch {
            userUseCases.getAllUsers()
                .collect { users ->
                    _uiState.update { it.copy(users = users) }
                }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        false
    ) */

    /*
    Для небольшого приложения иметь пару flows для синхронизации с репозиторием - не критично,
    clean architecture соблюдена, так как данные текут из domain в presentation.
    Если экранов и flow много, то можно вынести все основные данные в data class AppDataState,
    инициализированный в domain слое и
    подписываться на него при инициализации локального UiState через
    SharingStarted.WhileSubscribed(), чтобы не терять в производительности.
     */
    init {
        viewModelScope.launch {
            userUseCases.getAllUsers()
                .collect { users ->
                    _uiState.update { it.copy(users = users) }
                }
        }
    }

    fun deleteUser(id: String) {
        viewModelScope.launch {
            userUseCases.deleteUser(id)
        }
    }
}

data class ListUsersUiState(
    val users: List<User> = listOf()
)