package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FacilitiesSection(
    facilities: List<String>
) {

    Text(
        text = "Facilities & Amenities",
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    )

    if (facilities.isEmpty()) {

        Text(
            text = "No facilities listed",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 12.sp
        )

    } else {

        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            facilities.forEach { facility ->

                FacilityChip(
                    facility = facility
                )
            }
        }
    }
}