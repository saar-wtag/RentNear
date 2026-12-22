package com.example.rentnear.ui.addproperty.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FacilitiesSelector(
    selectedFacilities: List<String>,
    onFacilityClick: (String) -> Unit
) {
    val facilities = listOf(
        "GENERATOR",
        "ELEVATOR",
        "SECURITY",
        "PARKING",
        "BALCONY",
        "GAS",
        "WIFI"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Facilities & Amenities",
            style = MaterialTheme.typography.titleMedium
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            facilities.forEach { facility ->

                val selected = facility in selectedFacilities

                FilterChip(
                    selected = selected,
                    onClick = {
                        onFacilityClick(facility)
                    },
                    label = {
                        Text(
                            when (facility) {
                                "GENERATOR" -> "Generator Backup"
                                "ELEVATOR" -> "Lift / Elevator"
                                "SECURITY" -> "Security 24/7"
                                "PARKING" -> "Parking"
                                "BALCONY" -> "Balcony"
                                "GAS" -> "Gas Supply"
                                "WIFI" -> "Wi-Fi"
                                else -> facility
                            }
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor =
                            MaterialTheme.colorScheme.primary,
                        selectedLabelColor =
                            MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
    }
}