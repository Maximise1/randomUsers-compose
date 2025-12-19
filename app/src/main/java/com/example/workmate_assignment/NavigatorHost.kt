package com.example.workmate_assignment

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.example.workmate_assignment.presentation.navigation.Destination
import com.example.workmate_assignment.presentation.navigation.Navigator
import com.example.workmate_assignment.presentation.ui.CreateUserScreen
import com.example.workmate_assignment.presentation.ui.ListUsersScreen
import com.example.workmate_assignment.presentation.ui.ShowUserScreen
import com.example.workmate_assignment.presentation.ui.composables.AppTopBar

@Composable
fun NavigatorHost(
    navigator: Navigator
) {
    Scaffold(
        topBar = { AppTopBar(
            currentScreen = navigator.current,
            navigateBack = { navigator.pop() }
        ) }
    ) { innerPadding ->
        when (val dest = navigator.current) {
            is Destination.ShowUser -> ShowUserScreen(
                user = dest.user,
                paddingValues = innerPadding
            )
            is Destination.CreateUser -> CreateUserScreen(
                paddingValues = innerPadding
            )
            is Destination.ListUsers -> ListUsersScreen(
                paddingValues = innerPadding
            )
        }
    }
}