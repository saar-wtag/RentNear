package com.example.rentnear.ui.map

import android.util.Log
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.BuildConfig
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.SortType
import com.example.rentnear.ui.discovery.utils.LocationRequester
import com.example.rentnear.ui.map.components.MapSearch
import com.example.rentnear.ui.map.components.PriceMarkerPill
import com.example.rentnear.ui.map.components.PropertyPreviewCard
import com.example.rentnear.ui.map.components.RadiusSelector
import com.example.rentnear.ui.map.components.SearchMode
import com.example.rentnear.ui.map.components.createRadiusCircle
import com.example.rentnear.ui.states.UserLocationState
import com.example.rentnear.ui.viewModels.LocationViewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.Style
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PolygonAnnotation
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.viewannotation.annotationAnchor
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import CurrentLocationButton

@Composable
fun MapScreen(
    propertyViewModel: PropertyViewModel = hiltViewModel(),
    locationViewModel: LocationViewModel = hiltViewModel(),
    onViewDetails: ((String) -> Unit)? = null,
    isDarkTheme: Boolean = isSystemInDarkTheme()
) {
    val locationState by locationViewModel.locationState.collectAsStateWithLifecycle()
    val state by propertyViewModel.propertyState.collectAsStateWithLifecycle()
    val mapStyleUri = if (isDarkTheme) Style.DARK else Style.MAPBOX_STREETS
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedProperty by remember { mutableStateOf<PropertyEntity?>(null) }
    val tealPrimary = MaterialTheme.colorScheme.primary
    val userLocation by propertyViewModel.userLocation.collectAsStateWithLifecycle()
    var selectedLocation by remember { mutableStateOf<Point?>(null) }
    // map search filter state
    var mapSearch by remember {
        mutableStateOf(MapSearch())
    }
    val centerPoint = locationState?.let { state ->
        val lon = state.longitude
        val lat = state.latitude
        if (lon != null && lat != null) {
            Point.fromLngLat(lon, lat)
        } else {
            Point.fromLngLat(90.4125, 23.8103)
        }
    }
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            zoom(11.0)
            center(centerPoint)
            pitch(0.0)
            bearing(0.0)
        }
    }

    fun searchAround(point: Point) {
        selectedLocation = point
        mapSearch = mapSearch.copy(
            searchMode = SearchMode.RADIUS,
            searchCenter = point,
            bounds = null
        )

        showBottomSheet = false
    }

    // filtered Properties
    val filteredProperties = remember(mapSearch, state.properties) {
        val center = mapSearch.searchCenter

        if (mapSearch.searchMode == SearchMode.RADIUS && center != null) {
            val searchLocation = UserLocationState(
                latitude = center.latitude(),
                longitude = center.longitude()
            )
            propertyViewModel.filterPropertiesByRadius(
                properties = state.properties,
                radius = mapSearch.radiusKm,
                searchCenter = searchLocation,

                )

        } else {
            state.properties
        }
    }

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
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(22.dp)),
        ) {

            MapboxMap(
                modifier = Modifier.fillMaxSize().padding(),
                style = {
                    MapStyle(
                        style = mapStyleUri
                    )
                },
                mapViewportState = mapViewportState,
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
                },
                onMapLongClickListener = { point ->
                    searchAround(point)
                    true
                }
            ) {

                // selected locaiton marker
                selectedLocation?.let {
                    point ->
                    Marker(
                        point = point,
                        color = Color.Green,
                    )
                }

                /*
                * Radius around the user location / specific selected location
                * */
                if (mapSearch.searchMode == SearchMode.RADIUS) {

                    mapSearch.searchCenter?.let { center ->
                        val polygon = remember(center, mapSearch.radiusKm) {
                            createRadiusCircle(
                                center = center,
                                radiusKm = mapSearch.radiusKm
                            )
                        }
                        polygon?.let { circle ->
                            PolygonAnnotation(
                                points = circle.coordinates()
                            ) {
                                fillColor = tealPrimary.copy(alpha = 0.15f)
                                fillOutlineColor = tealPrimary
                            }
                        }
                    }
                }
                // user lcoation
                userLocation?.let { location ->
                    ViewAnnotation(
                        options = viewAnnotationOptions {
                            geometry(Point.fromLngLat(location.longitude, location.latitude))
                            allowOverlap(true)
                            annotationAnchor {
                                anchor(ViewAnnotationAnchor.CENTER)
                            }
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
                // Render property markers on the map
                filteredProperties.forEach { property ->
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

            // radius search filter
            RadiusSelector(
                selectedRadius = mapSearch.radiusKm,
                onRadiusChange = { radius ->
                    val center = mapSearch.searchCenter
                        ?: userLocation?.let { location ->
                            Point.fromLngLat(
                                location.longitude,
                                location.latitude
                            )
                        }
                    mapSearch = mapSearch.copy(
                        searchMode = if (center != null)
                            SearchMode.RADIUS
                        else
                            SearchMode.ALL,
                        radiusKm = radius,
                        searchCenter = center,
                        bounds = null
                    )
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            )

            // current location button
            if(userLocation != null){
                CurrentLocationButton(
                    userLocation = userLocation,
                    mapViewportState = mapViewportState,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 24.dp)
                )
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
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        PropertyPreviewCard(
                            property = property,
                            title = property.title,
                            address = property.address,
                            monthlyRent = property.monthlyRent,
                            imageModel = property.imageUrls.firstOrNull(),
                            onViewDetails = onViewDetails
                        )
                    }
                }
            }
        }
    }
}

