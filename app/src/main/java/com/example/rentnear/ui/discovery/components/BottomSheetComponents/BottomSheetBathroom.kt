package com.example.rentnear.ui.discovery.components.BottomSheetComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.states.PropertyFilter

@Composable
fun BottomSheetBathroom(
    filterState: PropertyFilter,
    onSelect: (number: Int) -> Unit,
) {
    Text("Bathrooms", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val numberOffBathrooms =
            mapOf<Int, String>(
                1 to "1",
                2 to "2",
                3 to "3",
                4 to "4",
                5 to "5+",
            )
        numberOffBathrooms.forEach { (number, label) ->
            val isSelected = filterState.minBathrooms == number
            FilterChip(
                selected = isSelected,
                onClick = {
                    onSelect(
                        number,
                    )
                },
                label = {
                    Text(label)
                },
                shape = CircleShape,
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor =
                            MaterialTheme.colorScheme.primary,
                        selectedLabelColor =
                            MaterialTheme.colorScheme.onPrimary,
                        containerColor =
                            MaterialTheme.colorScheme.surface,
                    ),
                border = null,
            )
        }
    }
}
