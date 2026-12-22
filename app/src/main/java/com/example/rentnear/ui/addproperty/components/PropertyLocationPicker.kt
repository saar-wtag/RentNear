package com.example.rentnear.ui.addproperty.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mapbox.geojson.Point
import com.mapbox.maps.Style
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker
import com.mapbox.maps.extension.compose.style.MapStyle

@Composable
fun PropertyLocationPicker(
    selectedLocation: Point?,
    onLocationSelected: (Point) -> Unit
) {
    val defaultLocation = Point.fromLngLat(
        90.4125,
        23.8103
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(selectedLocation ?: defaultLocation)
            zoom(11.0)
            pitch(0.0)
            bearing(0.0)
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (selectedLocation == null) {
                "Tap the map to select the property location"
            } else {
                "Property location selected"
            },
            color = primaryColor,
            style = MaterialTheme.typography.bodyMedium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            MapboxMap(
                modifier = Modifier.fillMaxSize(),
                mapViewportState = mapViewportState,
                style = {
                    MapStyle(
                        style = Style.MAPBOX_STREETS
                    )
                },
                onMapClickListener = { point ->
                    onLocationSelected(point)
                    true
                }
            ) {
                selectedLocation?.let { point ->
                    Marker(
                        point = point,
                        color = primaryColor
                    )
                }
            }
        }

        selectedLocation?.let { point ->
            Text(
                text = "Latitude: %.5f, Longitude: %.5f".format(
                    point.latitude(),
                    point.longitude()
                ),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}