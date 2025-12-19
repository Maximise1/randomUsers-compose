package com.example.workmate_assignment.presentation.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NationalitySelectorField(
    selectedCode: String?,
    nationalities: Map<String, String>,
    onSelected: (String) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val selectedText = selectedCode?.let { nationalities[it] } ?: ""

    val inactiveColors = OutlinedTextFieldDefaults.colors(
        disabledTextColor = MaterialTheme.colorScheme.onSurface,
        disabledBorderColor = MaterialTheme.colorScheme.outline,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val activeColors = OutlinedTextFieldDefaults.colors(
        disabledTextColor = MaterialTheme.colorScheme.primary,
        disabledBorderColor = MaterialTheme.colorScheme.primary,
        disabledLabelColor = MaterialTheme.colorScheme.primary
    )

    val colors = if (showSheet) activeColors else inactiveColors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showSheet = true }
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            label = { Text("Nationality") },
            readOnly = true,
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
            colors = colors
        )
    }

    if (showSheet) {
        NationalityBottomSheet(
            nationalities = nationalities,
            onSelect = onSelected,
            onDismiss = { showSheet = false }
        )
    }
}
