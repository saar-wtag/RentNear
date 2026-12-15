package com.example.rentnear.ui.map.components

import android.util.Log
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.viewModels.PropertyViewModel

@Composable
fun PropertyPreviewSummary(property: PropertyEntity,
                    propertyViewModel: PropertyViewModel = hiltViewModel()
) {
    // convert to hiuman readable format.

    val userLocation by propertyViewModel.userLocation.collectAsStateWithLifecycle()


    Log.d("PropertyPreviewSummary", "${userLocation}")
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
        Row() {
            Icon(
                imageVector = Icons.Default.Bed,
                contentDescription = "property bed, room , size desctiption",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text =
                    "${property.bedrooms} Beds • " +
                            "${property.bathrooms} Baths • " +
                            "${property.floorAreaSqFt} sq. ft.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
       Row(
           verticalAlignment = Alignment.CenterVertically,
           horizontalArrangement = Arrangement.spacedBy(4.dp),
       ) {
           Icon(
               imageVector = Icons.Default.LocationOn,
               contentDescription = "property location",
               modifier = Modifier.size(16.dp),
               tint = MaterialTheme.colorScheme.primary,

           )
           Text(
               style = MaterialTheme.typography.bodySmall,
               text= (if (property.address.isNotBlank()) property.address else property.area  ) + " • ${distanceInKm}",
               maxLines = 1,
               softWrap = false,
               modifier = Modifier.horizontalScroll(rememberScrollState())
           )
       }

    }
}
