package com.example.rentnear.ui.discovery.components.BottomSheetComponents

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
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
fun BottomSheetBedroom(
    filterState: PropertyFilter,
    onSelect: (number: Int) -> Unit,
) {
    Text(
        "Bedrooms",
        fontWeight = FontWeight.Bold,
    )
    Row(
        modifier =
            Modifier
                .imePadding()
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val options =
            mapOf(
                0 to "Any",
                1 to "1",
                2 to "2",
                3 to "3",
                4 to "4",
                5 to "5+",
            )

        options.forEach { (number, label) ->
            val isSelected =
                when (number) {
                    0 ->
                        filterState.minBedrooms == 1 &&
                            filterState.maxBedrooms == null
                    5 ->
                        filterState.minBedrooms == 5 &&
                            filterState.maxBedrooms == null
                    else ->
                        filterState.minBedrooms == number &&
                            filterState.maxBedrooms == number
                }

            FilterChip(
                selected = isSelected,
                onClick = { onSelect(number) },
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
