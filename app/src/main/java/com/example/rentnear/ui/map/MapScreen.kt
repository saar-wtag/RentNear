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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.BuildConfig
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.SortType
import com.example.rentnear.ui.discovery.utils.LocationRequester
import com.example.rentnear.ui.map.components.CurrentLocationButton
import com.example.rentnear.ui.map.components.MapSearch
import com.example.rentnear.ui.map.components.PriceMarkerPill
import com.example.rentnear.ui.map.components.PropertyPreviewCard
import com.example.rentnear.ui.map.components.RadiusSelector
import com.example.rentnear.ui.map.components.SearchMode
import com.example.rentnear.ui.map.components.createRadiusCircle
import com.example.rentnear.ui.states.UserLocationState
import com.example.rentnear.ui.viewModels.LocationViewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel
import com.example.rentnear.workers.NetworkObserver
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.CircularProgressIndicator
import androidx.core.content.ContextCompat
import com.mapbox.common.Cancelable
@Composable
fun MapScreen(
    propertyViewModel: PropertyViewModel = hiltViewModel(),
    locationViewModel: LocationViewModel = hiltViewModel(),
    onViewDetails: ((String) -> Unit)? = null,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
) {
    val context = LocalContext.current
    val mapStyleUri = if (isDarkTheme) Style.DARK else Style.MAPBOX_STREETS
    val state by propertyViewModel.propertyState.collectAsStateWithLifecycle()
    val userLocation by propertyViewModel.userLocation.collectAsStateWithLifecycle()
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedProperty by remember { mutableStateOf<PropertyEntity?>(null) }
    val tealPrimary = MaterialTheme.colorScheme.primary
    var selectedLocation by remember { mutableStateOf<Point?>(null) }
    // map search filter state
    var mapSearch by remember {
        mutableStateOf(MapSearch())
    }
    var hasCenteredInitially by remember { mutableStateOf(false) }
    val networkObserver = remember { NetworkObserver(context.applicationContext) }
    val isConnected by networkObserver.isConnected.collectAsStateWithLifecycle(initialValue = true)
    var isOfflineMapReady by remember(mapStyleUri) { mutableStateOf<Boolean?>(null) }

    // users lcotion in mapbox point
    val centerPoint =
        userLocation?.let { location ->
            Point.fromLngLat(
                location.longitude,
                location.latitude,
            )
        }
    val mapViewportState =
        rememberMapViewportState {
            setCameraOptions {
                zoom(11.0)
                center(centerPoint ?: Point.fromLngLat(90.4125, 23.8103))
                pitch(0.0)
                bearing(0.0)
            }
        }


    DisposableEffect(isConnected, mapStyleUri) {

        var active = true
        var styleDownload: Cancelable? = null
        var tileDownload: Cancelable? = null

        val mainExecutor = ContextCompat.getMainExecutor(context)

        OfflineRegionManager.isMapDownloaded(mapStyleUri) { downloaded ->

            mainExecutor.execute {

                if (active) {

                    isOfflineMapReady = downloaded

                    if (isConnected && !downloaded) {

                        styleDownload =
                            OfflineRegionManager.downloadStylePack(
                                mapStyleUri
                            ) { styleDownloaded ->

                                mainExecutor.execute {

                                    if (active && styleDownloaded) {

                                        tileDownload =
                                            OfflineRegionManager.downloadRegion(
                                                mapStyleUri
                                            ) { regionDownloaded ->

                                                mainExecutor.execute {
                                                    if (active) {
                                                        isOfflineMapReady =
                                                            regionDownloaded
                                                    }
                                                }
                                            }
                                    }
                                }
                            }
                    }
                }
            }
        }

        onDispose {
            active = false
            styleDownload?.cancel()
            tileDownload?.cancel()
        }
    }
    fun searchAround(
        point: Point,
        radius: Int = mapSearch.radiusKm,
    ) {
        selectedLocation = point
        mapSearch =
            mapSearch.copy(
                searchMode = SearchMode.RADIUS,
                searchCenter = point,
                radiusKm = radius,
                bounds = null,
            )

        showBottomSheet = false
    }

    fun clearRadiusSearch() {
        selectedLocation = null
        showBottomSheet = false

        mapSearch =
            MapSearch(
                radiusKm = mapSearch.radiusKm,
            )
    }

    fun moveCamera(
        point: Point,
        zoomLevel: Double = 14.0,
    ) {
        mapViewportState.idle()
        mapViewportState.setCameraOptions {
            center(point)
            zoom(zoomLevel)
            pitch(0.0)
            bearing(0.0)
        }
    }

    // cneter the camrea when user location is available
    LaunchedEffect(
        centerPoint,
    ) {
        val point = centerPoint ?: return@LaunchedEffect
        if (!hasCenteredInitially && !mapSearch.isRadiusActive) {
            moveCamera(
                point = point,
                zoomLevel = 13.0,
            )
            hasCenteredInitially = true
        }
    }

    LocationRequester(
        onLocationUpdate = { latitude, longitude ->
            Log.d("MapScreen", "Location update: $latitude, $longitude")
            propertyViewModel.updateLocation(latitude, longitude)
            locationViewModel.getAddress(
                latitude,
                longitude,
                accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN,
            )
        },
        onPermissionDenied = {
            if (state.sortType == SortType.DISTANCE) {
                propertyViewModel.onSortType(SortType.DEFAULT)
            }
        },
    )

    // filtered Properties
    val filteredProperties =
        remember(mapSearch, state.properties) {
            val center = mapSearch.searchCenter

            if (mapSearch.isRadiusActive && center != null) {
                val searchLocation =
                    UserLocationState(
                        latitude = center.latitude(),
                        longitude = center.longitude(),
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

    val radiusPolygon =
        remember(mapSearch) {
            val center = mapSearch.searchCenter

            if (mapSearch.isRadiusActive && center != null) {
                createRadiusCircle(
                    center = center,
                    radiusKm = mapSearch.radiusKm,
                )
            } else {
                null
            }
        }
    if (!isConnected && isOfflineMapReady != true) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isOfflineMapReady == null) {

                CircularProgressIndicator()

            } else {

                Text(
                    text = "Map unavailable offline. " +
                            "You can still browse properties in Discovery.",
                    modifier = Modifier.padding(24.dp)
                )
            }
        }

        return
    }
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        if (!isConnected) {
            Text(
                text = "Offline mode: Only downloaded map areas are available.",
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer
                    )
                    .padding(12.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
        // header
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(22.dp)),
        ) {
            MapboxMap(
                modifier = Modifier.fillMaxSize().padding(),
                mapViewportState = mapViewportState,
                style = {
                    MapStyle(
                        style = mapStyleUri,
                    )
                },
                onMapClickListener = {
                    showBottomSheet = false
                    false
                },
                onMapLongClickListener = { point ->
                    hasCenteredInitially = true
                    searchAround(point)
                    true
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
            ) {
                // selected locaiton marker
                selectedLocation?.let { point ->
                    Marker(
                        point = point,
                        color = Color.Green,
                    )
                }

                /*
             * Radius around the user location / specific selected location
             * */
                if (mapSearch.isRadiusActive) {
                    radiusPolygon?.let { circle ->
                        PolygonAnnotation(
                            points = circle.coordinates(),
                        ) {
                            fillColor = tealPrimary.copy(alpha = 0.15f)
                            fillOutlineColor = tealPrimary
                        }
                    }
                }
                // user lcoation
                userLocation?.let { location ->
                    ViewAnnotation(
                        options =
                            viewAnnotationOptions {
                                geometry(
                                    Point.fromLngLat(
                                        location.longitude,
                                        location.latitude
                                    )
                                )
                                allowOverlap(true)
                                annotationAnchor {
                                    anchor(ViewAnnotationAnchor.CENTER)
                                }
                            },
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.background,
                                        shape = CircleShape,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Property location",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                    }
                }
                // Render property markers on the map
                filteredProperties.forEach { property ->
                    key(property.id) {
                        val options =
                            remember(property.longitude, property.latitude) {
                                viewAnnotationOptions {
                                    geometry(
                                        Point.fromLngLat(
                                            property.longitude,
                                            property.latitude
                                        )
                                    )
                                    allowOverlap(true)
                                    annotationAnchor {
                                        anchor(ViewAnnotationAnchor.BOTTOM)
                                    }
                                }
                            }

                        ViewAnnotation(options = options) {
                            PriceMarkerPill(
                                monthlyRent = property.monthlyRent,
                                isSelected =
                                    showBottomSheet &&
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
                selectedRadius =
                    if (mapSearch.isRadiusActive) {
                        mapSearch.radiusKm
                    } else {
                        null
                    },
                onRadiusChange = { radius ->
                    if (radius == null) {
                        clearRadiusSearch()
                    } else {
                        val center = mapSearch.searchCenter ?: centerPoint
                        center?.let { point ->
                            searchAround(
                                point = point,
                                radius = radius,
                            )
                        }
                    }
                },
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
            )

            // current location button
            centerPoint?.let { point ->
                CurrentLocationButton(
                    onClick = {
                        hasCenteredInitially = true
                        showBottomSheet = false
                        if (mapSearch.isRadiusActive) {
                            searchAround(point)
                        }
                        moveCamera(point)
                    },
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(
                                end = 12.dp,
                                bottom = if (showBottomSheet) 240.dp else 24.dp
                            ),
                )
            }

            // bottom sheet
            androidx.compose.animation.AnimatedVisibility(
                visible = showBottomSheet && selectedProperty != null,
                modifier =
                    Modifier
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
                            onViewDetails = onViewDetails,
                        )
                    }
                }
            }
        }
    }
}