package com.example.rentnear.ui.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.viewModels.PropertyViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun propertySummary(property: PropertyEntity,
                    propertyViewModel: PropertyViewModel = hiltViewModel()
                    ) {
    // convert to hiuman readable format.

    val userLocation by propertyViewModel.userLocation.collectAsStateWithLifecycle()

    // calcualte the distance from current locatipn

    val distanceInKm = userLocation?.let{ curLoc ->
        val distance = propertyViewModel.calculateDistance(
            userLocation = curLoc,
            propertyLocation = property,
        )
        "%.2f km away".format(distance / 1000f)
    }?: "Distance Unavailable"


//    Log.d("Distance", "${distance} ${distanceInKm} km")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(property.title, style = MaterialTheme.typography.titleMedium)
        Text(  style = MaterialTheme.typography.bodySmall, text= (if (property.address.isNotBlank()) property.address else property.area  ) + " • ${distanceInKm} km away")
        Text(
            text =
                "${property.bedrooms} Beds • " +
                    "${property.bathrooms} Baths • " +
                    "${property.floorAreaSqFt} sq. ft.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
