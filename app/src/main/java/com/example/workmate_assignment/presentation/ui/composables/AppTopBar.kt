package com.example.workmate_assignment.presentation.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.workmate_assignment.presentation.navigation.Destination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    currentScreen: Destination,
    navigateBack: () -> Unit,
) {
    val title = when (val dest = currentScreen) {
        is Destination.ShowUser -> dest.user.fullName
        is Destination.CreateUser -> "Generate user"
        is Destination.ListUsers -> "All users"
    }

    val showGradient = currentScreen is Destination.ShowUser

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (showGradient) {
                        Modifier.background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                )
                            )
                        )
                    } else Modifier
                )
        ) {

            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                ),
                navigationIcon = {
                    if (currentScreen != Destination.CreateUser) {
                        Box(
                            modifier = Modifier
                                .shadow(6.dp, CircleShape, clip = false)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .size(36.dp)
                                .clickable(onClick = navigateBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                title = {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (showGradient) Color.White else Color.Black
                        )
                    }
                },
                actions = {
                    if (currentScreen != Destination.CreateUser) {
                        Spacer(Modifier.width(36.dp))
                    }
                }
            )
        }

        if (!showGradient) {
            HorizontalDivider(thickness = 1.dp)
        }
    }
}