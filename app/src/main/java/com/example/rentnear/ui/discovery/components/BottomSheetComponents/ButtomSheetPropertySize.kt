package com.example.rentnear.ui.discovery.components.BottomSheetComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.states.PropertyFilter

@Composable
fun BottomSheetPropertySize(
    filterState: PropertyFilter,
    onFilterChange: (min: Int?, max: Int?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Property Size", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = filterState.minArea?.toString() ?: "" ,
                onValueChange = {
                    input ->
                    val minVal = input.filter { it.isDigit() }.toIntOrNull()
                    onFilterChange(minVal, filterState.maxArea)
                },
                label = { Text("Min Sq. Ft.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = filterState.maxArea?.toString() ?: "",
                onValueChange = { input ->
                    val maxVal = input.filter { it.isDigit() }.toIntOrNull()
                    onFilterChange(filterState.minArea, maxVal)
                },
                label = { Text("Max Sq. Ft.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
