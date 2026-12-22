package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mapbox.geojson.Point
import com.mapbox.maps.Style
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.rememberMapState
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.plugin.gestures.generated.GesturesSettings
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions

@Composable
fun PropertyMiniMap(
    latitude: Double,
    longitude: Double,
    isDarkTheme:Boolean = isSystemInDarkTheme()
){

    val propertyPoint = remember(latitude, longitude) {
        Point.fromLngLat(longitude, latitude)

    }

    val mapViewportState = rememberMapViewportState{
        setCameraOptions {
            center(propertyPoint)
            zoom(14.5)
            pitch(0.0)
            bearing(0.0)
        }
    }
    val mapStyleUri = if (isDarkTheme) Style.DARK else Style.MAPBOX_STREETS

    val mapState = rememberMapState {
        gesturesState.gesturesSettings = GesturesSettings{
            scrollEnabled = false
            pinchToZoomEnabled = false
            rotateEnabled = false
            pitchEnabled = false
            doubleTapToZoomInEnabled = false
        }
    }

    LaunchedEffect(propertyPoint) {
        mapViewportState.setCameraOptions {
            center(propertyPoint)
            zoom(14.5)
        }
    }

    MapboxMap(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(10.dp)),
        mapViewportState = mapViewportState,
        style = {
            MapStyle(
                style = mapStyleUri
            )
        },
        mapState = mapState,
    ) {

        ViewAnnotation(
            options = viewAnnotationOptions {
                geometry(propertyPoint)
                allowOverlap(true)
            }
        ) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.background,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = "Property location",
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }


}