package com.example.rentnear.ui.map

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.R
import com.example.rentnear.BuildConfig
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.SortType
import com.example.rentnear.ui.discovery.utils.LocationRequester
import com.example.rentnear.ui.map.components.PriceMarkerPill
import com.example.rentnear.ui.map.components.PropertyPreviewCard
import com.example.rentnear.ui.viewModels.LocationViewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PolygonAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.viewannotation.annotationAnchor
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions


private val MapTeal = Color(0xFF07665F)
@Composable
fun MapScreen(
    propertyViewModel: PropertyViewModel = hiltViewModel(),
    locationViewModel: LocationViewModel = hiltViewModel(),
    onViewDetails:((PropertyEntity)->Unit)? = null
    ) {
    val locationState by locationViewModel.locationState.collectAsStateWithLifecycle()
    val state by propertyViewModel.propertyState.collectAsStateWithLifecycle()

    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedProperty by remember { mutableStateOf<PropertyEntity?>(null) }
    val tealPrimary = Color(0xFF0E5A56)

    // floadting search control state
    var radiusKm by remember { mutableIntStateOf(3) }
    var query by remember { mutableStateOf("") }
    var appliedQuery by remember { mutableStateOf("") }
//    var searchCenter by remember { mutableStateOf() }

    LocationRequester(
        onLocationUpdate = { latitude, longitude ->
            Log.d("MapScreen", "Location update: $latitude, $longitude")
            propertyViewModel.updateLocation(latitude, longitude)
            locationViewModel.getAddress(
                latitude,
                longitude,
                accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
            )
        },
        onPermissionDenied = {
            if (state.sortType == SortType.DISTANCE) {
                propertyViewModel.onSortType(SortType.DEFAULT)
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)

    ) {


        // header
        val centerPoint = locationState?.let { state ->
            val lon = state.longitude
            val lat = state.latitude
            if (lon != null && lat != null) {
                Point.fromLngLat(lon, lat)
            } else {
                Point.fromLngLat(90.4125, 23.8103)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(22.dp)),
        ) {

            MapboxMap(

                modifier = Modifier.fillMaxSize().padding(),
                mapViewportState = rememberMapViewportState {
                    setCameraOptions {
                        zoom(11.0)
                        center(centerPoint)
                        pitch(0.0)
                        bearing(0.0)
                    }
                },
                onMapClickListener = {
                    showBottomSheet = false
                    false
                },
                scaleBar = {
                    ScaleBar(modifier = Modifier.padding(top = 60.dp))
                },
                logo = {
                    Logo(modifier = Modifier.padding(bottom = 40.dp))
                },
                attribution = {
                    Attribution(modifier = Modifier.padding(bottom = 40.dp))
                }
            ) {
                // Render property markers on the map
                state.properties.forEach { property ->
                    key(property.id) {
                        val options = remember(property.longitude, property.latitude) {
                            viewAnnotationOptions {
                                geometry(Point.fromLngLat(property.longitude, property.latitude))
                                allowOverlap(true)
                                annotationAnchor {
                                    anchor(ViewAnnotationAnchor.BOTTOM)
                                }
                            }
                        }

                        ViewAnnotation(options = options) {
                            PriceMarkerPill(
                                monthlyRent = property.monthlyRent,
                                isSelected = showBottomSheet &&
                                        selectedProperty?.id == property.id,
                                activeColor = tealPrimary,
                                onClick = {
                                    selectedProperty = property
                                    showBottomSheet = true
                                },
                            )
                        }
                    }
                }
            }

            // bottom sheet
            androidx.compose.animation.AnimatedVisibility(
                visible = showBottomSheet && selectedProperty != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = 24.dp),
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                selectedProperty?.let { property ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                    ) {
//                        Text(
//                            text = "৳${property.monthlyRent}/mo",
//                            modifier = Modifier.padding(16.dp),
//                            color = MapTeal,
//                            fontWeight = FontWeight.Bold,
//                        )

                        PropertyPreviewCard(
                            property = property,
                            title = property.title,
                            address = property.address,
                            monthlyRent = property.monthlyRent,
                            imageModel = property.imageUrls[0],
                            onViewDetails = {
                                onViewDetails?.invoke(property)
                            }
                        )
                    }
                }
            }

        }
    }
}
