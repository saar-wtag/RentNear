package com.example.rentnear.ui.discovery
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.BuildConfig
import com.example.rentnear.ui.discovery.components.DisplayCurrentLocation
import com.example.rentnear.ui.discovery.components.LocationDeniedCard
import com.example.rentnear.ui.discovery.components.SortDropdown
import com.example.rentnear.ui.discovery.components.SortType
import com.example.rentnear.ui.discovery.utils.LocationRequester
import com.example.rentnear.ui.viewModels.AuthviewModel
import com.example.rentnear.ui.viewModels.LocationViewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel
import com.example.rentnear.workers.NetworkObserver
import com.example.rentnear.workers.triggerImmediateSync

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    viewModel: PropertyViewModel = hiltViewModel(),
    authViewModel: AuthviewModel = hiltViewModel(),
    locationViewModel: LocationViewModel = hiltViewModel(),
    onViewDetails: (String) -> Unit = {},
    networkObserver: NetworkObserver? = null,
) {
    val context = LocalContext.current
    val actualNetworkObserver = networkObserver ?: remember { NetworkObserver(context) }
    val state by viewModel.propertyState.collectAsStateWithLifecycle()
    val session by authViewModel.currentSesssion.collectAsStateWithLifecycle()
    val favourites by viewModel.favouriteIds.collectAsStateWithLifecycle()
    var showBottomSheet by remember { mutableStateOf(false) }
    val locationState by locationViewModel.locationState.collectAsStateWithLifecycle()
    val isConnected by actualNetworkObserver.isConnected.collectAsStateWithLifecycle(initialValue = true)
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    // location share deniar state
    var isLocationDenied by remember { mutableStateOf(false) }

    // start tracking location
    LocationRequester(
        onLocationUpdate = { latitude, longitude ->
            Log.d("location", "$latitude, $longitude")
            isLocationDenied = false

            // nearest Distanced houses
            viewModel.updateLocation(latitude, longitude)

            // get the current address
            locationViewModel.getAddress(
                latitude,
                longitude,
                accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN,
            )
        },
        onPermissionDenied = {
            isLocationDenied = true
            // if denied, then show the default results
            if (state.sortType == SortType.DISTANCE) {
                viewModel.onSortType(SortType.DEFAULT)
            }
        },
    )

    // event listener
    LaunchedEffect(isConnected) {
        if (isConnected) {
            viewModel.refreshProperties()
            triggerImmediateSync(context)
        }
    }

    Log.d("properties", "${state.properties.size}")

    Column(
        modifier =
            Modifier
                .imePadding()
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        DisplayCurrentLocation(

            address = locationState.address,
            isLoading = locationState.isLoading,
            error = locationState.error,
            permissionDenied = isLocationDenied,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextField(
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            showBottomSheet = true
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterAlt,
                            contentDescription = "Filter Icon",
                        )
                    }
                },
                value = state.searchQuery,
                onValueChange = {
                    viewModel.onSearchQueryChange(it)
                },
                label = {
                    Text("Search your property")
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        disabledContainerColor = MaterialTheme.colorScheme.background,
                        focusedIndicatorColor = MaterialTheme.colorScheme.background,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.background,
                        disabledIndicatorColor = MaterialTheme.colorScheme.background,
                        focusedTextColor = MaterialTheme.colorScheme.primary,
                        unfocusedTextColor = MaterialTheme.colorScheme.primary,
                        disabledTextColor = MaterialTheme.colorScheme.primary,
                    ),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        // filter chips
        PropertyFilter(
            propertyType = state.filters.propertyType,
            onPropertyTypeChange = {
                viewModel.onPropertyTypeChange(it)
            },
        )
        // Number of porperty
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${state.properties.size} homes nearby",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
            SortDropdown(
                selectedSort = state.sortType,
                isLocationAvailable = state.isLocationAvailable,
                onSortSelected = { sortType ->
                    Log.d("sortType", "$sortType")
                    viewModel.onSortType(sortType)
                },
            )
        }
        // show loading indicator and properties
        when {
            isSyncing -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // show network loading
            state.isRefreshing && !state.isLoading -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            state.isLoading && state.properties.isNotEmpty() -> {
                CircularProgressIndicator()
            }

            state.properties.isEmpty() && state.error != null -> {
                state.error?.let { text ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(text = text)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.refreshProperties()
                            },
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }

            state.properties.isEmpty() && !state.isRefreshing && !state.isLoading -> {
                Text(
                    text = "No properties found",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> {
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = state.properties,
                        key = { it.id },
                    ) { property ->
                        propertyCard(
                            property,
                            isFavourite = favourites.contains(property.id),
                            onFavourite = {
                                Log.d("favourite", "clicked")
                                viewModel.toggleFavouriteProperty(property.id, session?.email) { isAdded ->
                                    val message =
                                        if (isAdded) {
                                            "Added to favourites"
                                        } else {
                                            "Removed from favourites"
                                        }
                                    Log.d("favourite", "Show Toast")
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            },
                            onClick = {
                                onViewDetails(property.id)
                            },
                        )
                    }
                }
            }
        }
    }
    // BottomSheet Filter view
    if (showBottomSheet) {
        BottomSheetFilter(
            onApply = { selectedFilters ->
                Log.d("sheet", "$selectedFilters")
                viewModel.applyFilters(selectedFilters)
            },
            currentFilters = state.filters,
            onDismissRequest = {
                showBottomSheet = false
            },
        )
    }
}
