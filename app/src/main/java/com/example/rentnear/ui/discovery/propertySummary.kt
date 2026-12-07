package com.example.rentnear.ui.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.property.SamplePropertyEntity
import java.text.NumberFormat

@Composable
fun propertySummary(property: SamplePropertyEntity) {
    // convert to hiuman readable format.


    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(property.title, style = MaterialTheme.typography.titleMedium)
        Text(if (property.address.isNotBlank()) property.address else property.area)
        Text(
            text = "${property.bedrooms} Beds • " +
                    "${property.bathrooms} Baths • " +
                    "${property.floorAreaSqFt} sq. ft.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}