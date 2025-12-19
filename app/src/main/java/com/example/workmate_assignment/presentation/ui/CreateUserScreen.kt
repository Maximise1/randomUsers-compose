package com.example.workmate_assignment.presentation.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.workmate_assignment.domain.usecase.UserUseCases
import com.example.workmate_assignment.presentation.navigation.Destination
import com.example.workmate_assignment.presentation.navigation.Navigator
import com.example.workmate_assignment.presentation.ui.composables.GenderSelector
import com.example.workmate_assignment.presentation.ui.composables.NSlider
import com.example.workmate_assignment.presentation.ui.composables.NationalitySelectorField
import com.example.workmate_assignment.presentation.viewmodels.CreateUserViewModel
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateUserScreen(
    viewModel: CreateUserViewModel = koinViewModel(),
    navigator: Navigator = getKoin().get(),
    paddingValues: PaddingValues
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.navigateToNextScreen) {
        if (uiState.navigateToNextScreen) {
            navigator.navigate(Destination.ListUsers)
            viewModel.onNavigationHandled()
        }
    }

    LaunchedEffect(uiState.isError) {
        if (uiState.isError) {
            Toast.makeText(
                context,
                "${uiState.progressMessage} Check your internet connection or try again later.",
                Toast.LENGTH_LONG
            ).show()
            viewModel.onErrorHandled()
        }
    }

    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NationalitySelectorField(
                selectedCode = uiState.nationality,
                nationalities = nationalities,
                onSelected = { code ->
                    viewModel.selectNationality(code)
                }
            )
            GenderSelector(
                selectedGender = uiState.gender,
                onGenderSelected = { gender -> viewModel.selectGender(gender) }
            )

            Text("How many users would you like to generate?")
            NSlider(
                value = uiState.n,
                onValueChange = { n -> viewModel.setN(n) },
                range = 1..20
            )

            Spacer(Modifier.weight(1f))

            if (uiState.loading) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(uiState.progressMessage ?: "Loading…")
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = {
                            uiState.progressPercent / 100f
                        },
                        color = ProgressIndicatorDefaults.linearColor,
                        trackColor = ProgressIndicatorDefaults.linearTrackColor,
                        strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            navigator.navigate(Destination.ListUsers)
                        }
                    ) {
                        Text("Inspect generated users")
                    }

                    Button(
                        onClick = {
                            viewModel.createUser()
                        }
                    ) {
                        Text("Generate")
                    }
                }
            }
        }
    }
}

val nationalities = mapOf(
    "AU" to "Australia",
    "BR" to "Brazil",
    "CA" to "Canada",
    "CH" to "Switzerland",
    "DE" to "Germany",
    "DK" to "Denmark",
    "ES" to "Spain",
    "FI" to "Finland",
    "FR" to "France",
    "GB" to "United Kingdom",
    "IE" to "Ireland",
    "IN" to "India",
    "IR" to "Iran",
    "MX" to "Mexico",
    "NL" to "Netherlands",
    "NO" to "Norway",
    "NZ" to "New Zealand",
    "RS" to "Serbia",
    "TR" to "Turkey",
    "UA" to "Ukraine",
    "US" to "United States"
)