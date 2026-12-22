package com.example.rentnear.ui.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PropertyFilter(
    propertyType: String,
    onPropertyTypeChange: (String) -> Unit,
) {
    val propertyTypes =
        listOf<String>(
            "All",
            "Apartment",
            "House",
            "Studio",
            "Duplex",
            "Sublet",
        )
    // selected
    var selected by remember {
        mutableStateOf("All")
    }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(propertyTypes) { item ->
            FilterChip(
                selected = selected == item,
                onClick = {
                    selected = item
                    onPropertyTypeChange(item)
                },
                label = {
                    Text(item)
                },
                shape = CircleShape,
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor =
                            MaterialTheme.colorScheme.primary,
                        selectedLabelColor =
                            MaterialTheme.colorScheme.onPrimary,
                        containerColor =
                            MaterialTheme.colorScheme.background,
                    ),
                border = null,
            )
        }
    }
}
