package com.example.rentnear.ui.discovery

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.viewModels.PropertyViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun propertySummary(property: PropertyEntity,
                    propertyViewModel: PropertyViewModel = hiltViewModel()
                    ) {
    // convert to hiuman readable format.


    // calcualte the distance from current locatipn
    val distance = propertyViewModel.calculateDistance(
        userLocation = propertyViewModel.userLocation.collectAsState().value!!,
        propertyLocation = property,
    )
    val distanceInKm = "%.2f".format(distance / 1000f)


    Log.d("Distance", "${distance} ${distanceInKm} km")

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
