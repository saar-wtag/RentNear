package com.example.rentnear.ui.discovery.components.BottomSheetComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.states.PropertyFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetAvailabilityApply(
    filterState: PropertyFilter,
    onAvailabilityChange: (String) -> Unit,
    onApply: (PropertyFilter) -> Unit,
    onDismissRequest: () -> Unit,
    scope: CoroutineScope,
    sheetState: SheetState,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Availability", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
        Row {
            val options = listOf("AVAILABLE", "RENTED")
            options.forEach { option ->
                FilterChip(
                    selected = filterState.availability == option,
                    onClick = {
                        onAvailabilityChange(option)
                    },
                    label = { Text(option) },
                )
            }
        }
    }
    HorizontalDivider()

    Button(
        onClick = {
            onApply(filterState)
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) {
                    onDismissRequest()
                }
            }
        },
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
    ) {
        Text("Apply filters")
    }
}
