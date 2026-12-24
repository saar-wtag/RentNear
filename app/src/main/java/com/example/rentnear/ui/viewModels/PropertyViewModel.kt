package com.example.rentnear.ui.viewModels

import android.content.Context
import android.location.Location
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Transaction
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.ui.discovery.components.SortType
import com.example.rentnear.ui.states.PropertyFilter
import com.example.rentnear.ui.states.PropertyState
import com.example.rentnear.ui.states.UserLocationState
import com.example.rentnear.workers.NetworkObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.filter

@HiltViewModel
class PropertyViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val propertyRepository: PropertyRepository,
        private val sessionManager: SessionManager,
        networkObserver: NetworkObserver,
    ) : ViewModel() {


        val isSyncing: StateFlow<Boolean> = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow("property_immediate_sync")
            .map{ infos -> infos.any { it.state == WorkInfo.State.RUNNING } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = false
            )
        private val _searchQuery = MutableStateFlow("")
        val searchQuery = _searchQuery.asStateFlow()
        private val _isRefreshing = MutableStateFlow(false)
        val isRefreshing = _isRefreshing.asStateFlow()
        private val _error = MutableStateFlow<String?>(null)
        val error = _error.asStateFlow()

        private val _filters = MutableStateFlow(PropertyFilter())
        val filters = _filters.asStateFlow()

        private val _sortType = MutableStateFlow(SortType.DEFAULT)
        val sortType = _sortType.asStateFlow()

        private val _userLocation = MutableStateFlow<UserLocationState?>(null)
        val userLocation = _userLocation.asStateFlow()

        private val _listingError = MutableStateFlow<String?>(null)
        val listingError = _listingError.asStateFlow()

        private val _deletingPropertyId = MutableStateFlow<String?>(null)
        val deletingPropertyId = _deletingPropertyId.asStateFlow()

        private val _myListingsFilter = MutableStateFlow("All")
        val myListingsFilter = _myListingsFilter.asStateFlow()
        private val _myListingsSearchQuery = MutableStateFlow("")
        val myListingsSearchQuery = _myListingsSearchQuery.asStateFlow()

        private val _myListingsSortType =
            MutableStateFlow(
                SortType.RECENTLY_ADDED,
            )
        val myListingsSortType = _myListingsSortType.asStateFlow()

        // observe all the properties
        // viewModel --> repo
        private val properties = propertyRepository.properties
        val discoveryState: StateFlow<PropertyState> =
            combine(
                searchQuery,
                properties,
                filters,
                isRefreshing,
                _error,
            ) { searchQuery, properties, filters, refreshing, error ->
                PropertyState(
                    properties =
                        properties.filter { property ->
                            (
                                // search Query
                                matchquery(property, searchQuery) &&
                                    // Filters
                                    matchFilters(property, filters)
                            )
                        },
                    searchQuery = searchQuery,
                    isLoading = properties.isEmpty() && refreshing,
                    isRefreshing = refreshing,
                    filters = filters,
                    error = error,
                )
            }.catch {
                emit(
                    PropertyState(
                        searchQuery = _searchQuery.value,
                        filters = filters.value,
                        isLoading = false,
                        error = it.message,
                    ),
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = PropertyState(),
            )

        val propertyState: StateFlow<PropertyState> =
            combine(
                discoveryState,
                sortType,
                userLocation,
            ) { state, sorttype, userLocation ->
                state.copy(
                    properties = sortProperties(state.properties, sorttype, userLocation),
                    sortType = sorttype,
                    isLocationAvailable = userLocation != null,
                )
            }.catch {
                emit(
                    PropertyState(
                        searchQuery = _searchQuery.value,
                        filters = _filters.value,
                        sortType = _sortType.value,
                        isLocationAvailable = _userLocation.value != null,
                        isLoading = false,
                        error = it.message,
                    ),
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = PropertyState(),
            )

        fun onSortType(type: SortType) {
            Log.d("sortType", "$type")
            _sortType.value = type
        }

        fun matchquery(
            property: PropertyEntity,
            searchQuery: String,
        ): Boolean =
            property.title.contains(searchQuery, ignoreCase = true) ||
                property.description.contains(searchQuery, ignoreCase = true) ||
                property.address.contains(searchQuery, ignoreCase = true) ||
                property.propertyType.contains(searchQuery, ignoreCase = true)

        fun matchFilters(
            property: PropertyEntity,
            filters: PropertyFilter,
        ): Boolean {
            val matchesPropertyType = filters.propertyType == "All" || property.propertyType.equals(filters.propertyType, ignoreCase = true)
            val matchesPrice =
                (filters.minPrice == null || property.monthlyRent >= filters.minPrice) &&
                    (filters.maxPrice == null || property.monthlyRent <= filters.maxPrice)
            val matchesBedrooms =
                (filters.minBedrooms == null || property.bedrooms >= filters.minBedrooms) &&
                    (filters.maxBedrooms == null || property.bedrooms <= filters.maxBedrooms)
            val matchesBathrooms = filters.minBathrooms == null || property.bathrooms >= filters.minBathrooms
            val matchesFacilities =
                filters.facilities.isEmpty() || filters.facilities.all { facility -> property.facilities.contains(facility) }
            val matchesLocation =
                filters.location.isEmpty() ||
                    property.address.contains(filters.location, ignoreCase = true) ||
                    property.area.contains(filters.location, ignoreCase = true)

            return matchesPropertyType && matchesPrice && matchesBedrooms && matchesBathrooms && matchesFacilities && matchesLocation
        }

        fun updateLocation(
            latitude: Double,
            longitude: Double,
        ) {
            _userLocation.value = UserLocationState(latitude, longitude)
        }

        fun calculateDistance(
            userLocation: UserLocationState,
            propertyLocation: PropertyEntity,
        ): Float {
            val results = FloatArray(1)
            val startLat = userLocation.latitude
            val startLng = userLocation.longitude
            val endLat = propertyLocation.latitude
            val endLng = propertyLocation.longitude
            Location.distanceBetween(startLat, startLng, endLat, endLng, results)
            return results[0]
        }

        fun filterPropertiesByRadius(
            properties: List<PropertyEntity>,
            radius: Int,
            searchCenter: UserLocationState,
        ): List<PropertyEntity> {
            val rediusInMeters = radius * 1000f
            return properties.filter { property ->
                val distance = calculateDistance(searchCenter, property)
                distance <= rediusInMeters
            }
        }

        val favouriteIds: StateFlow<List<String>> =
            sessionManager.currentSession
                .flatMapLatest { session ->
                    val email = session?.email
                    Log.d("FAV", "$email")
                    if (!email.isNullOrEmpty()) {
                        propertyRepository.favourites(email)
                    } else {
                        flowOf(emptyList())
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = emptyList(),
                )

        // favourite propertites
        val favouriteProperties =
            sessionManager.currentSession
                .flatMapLatest { session ->
                    val email = session?.email
                    if (!email.isNullOrEmpty()) {
                        propertyRepository.favouriteProperties(email)
                    } else {
                        flowOf(emptyList())
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = emptyList(),
                )

        private val allListings =
            sessionManager.currentSession
                .flatMapLatest { session ->
                    val email = session?.email
                    if (!email.isNullOrEmpty()) {
                        propertyRepository.obverseMylings(email)
                    } else {
                        flowOf(emptyList())
                    }
                }
        val myListings: StateFlow<List<PropertyEntity>> =
            combine(
                allListings,
                _myListingsFilter,
                _myListingsSearchQuery,
                _myListingsSortType,
            ) { listings, filter, query, sortType ->
                val filteredListings =
                    when (filter.uppercase()) {
                        "AVAILABLE" -> {
                            listings.filter {
                                it.availability.equals(
                                    "AVAILABLE",
                                    ignoreCase = true,
                                )
                            }
                        }

                        "RENTED" -> {
                            listings.filter {
                                it.availability.equals(
                                    "RENTED",
                                    ignoreCase = true,
                                )
                            }
                        }

                        else -> {
                            listings
                        }
                    }

                val searchQuery = query.trim()
                val searchedListings =
                    filteredListings.filter { property ->
                        property.title.contains(
                            searchQuery,
                            ignoreCase = true,
                        ) ||

                            property.area.contains(
                                searchQuery,
                                ignoreCase = true,
                            ) ||

                            property.address.contains(
                                searchQuery,
                                ignoreCase = true,
                            )
                    }
                sortProperties(
                    properties = searchedListings,
                    sortType = sortType,
                    userLocation = null,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

        fun setMyListingsFilter(filter: String) {
            _myListingsFilter.value = filter
        }

        fun setMyListingsSearchQuery(query: String) {
            _myListingsSearchQuery.value = query
        }
        fun setMyListingsSortType(sortType: SortType) {
            _myListingsSortType.value = sortType
        }
        init {
            refreshProperties()
            viewModelScope.launch {
                var initial = true
                networkObserver.isConnected.collect { connected ->
                    if (initial) {
                        initial = false
                    } else if (connected) {
                        refreshProperties()
                    }
                }
            }
        }
        fun applyFilters(newFilters: PropertyFilter) {
            _filters.value = newFilters
        }
        fun onPropertyTypeChange(propertyType: String) {
            _filters.update {
                it.copy(propertyType = propertyType)
            }
        }
        fun onSearchQueryChange(query: String) {
            _searchQuery.value = query
        }

        // fetch from the api
        fun refreshProperties() {
            if (_isRefreshing.value) {
                return
            }
            _isRefreshing.value = true
            _error.value = null
            viewModelScope.launch {
                try {
                    propertyRepository.refreshAll()
                    _isRefreshing.value = false
                    _error.value = null
                } catch (e: Exception) {
                    _isRefreshing.value = false
                    _error.value = "Unable to load properties"
                    Log.e("PropertyViewModel", "Failed to refresh properties", e)
                }
            }
        }

        // toggle favourite property
        fun toggleFavouriteProperty(
            propertyId: String,
            accountId: String?,
            onResult: (Boolean) -> Unit,
        ) {
            Log.d("favourite", "Entered viewmodel.toggleFavouriteProperty() --> accountID: $accountId, ProperId: $propertyId")
            viewModelScope.launch {
                try {
                    val isAdded = propertyRepository.toggleFavouriteProperty(propertyId, accountId)
                    Log.d("favourite", "isAdded: $isAdded")
                    onResult(isAdded)
                } catch (
                    e: Exception,
                ) {
                    _error.value = "Unable to save property to favourites"
                }
            }
        }

        fun sortProperties(
            properties: List<PropertyEntity>,
            sortType: SortType,
            userLocation: UserLocationState?,
        ): List<PropertyEntity> =
            when (sortType) {
                SortType.DEFAULT -> {
                    properties
                }

                SortType.PRICE_LOW_TO_HIGH -> {
                    properties.sortedBy { it.monthlyRent }
                }

                SortType.PRICE_HIGH_TO_LOW -> {
                    properties.sortedByDescending { it.monthlyRent }
                }

                SortType.DISTANCE -> {
                    if (userLocation != null) {
                        properties.sortedBy { calculateDistance(userLocation, it) }
                    } else {
                        properties
                    }
                }

                SortType.RECENTLY_ADDED -> {
                    properties.sortedByDescending {
                        it.createdAt
                    }
                }
            }

        fun clearListingError() {
            _listingError.value = null
        }

        fun updateListingAvailability(
            propertyId: String,
            availability: String,
        ) {
            val email = sessionManager.currentSession.value?.email

            if (email.isNullOrBlank()) {
                _listingError.value = "Please sign in"
                return
            }

            viewModelScope.launch {
                try {
                    _listingError.value = null
                    propertyRepository.updatePropertyAvailability(
                        propertyId = propertyId,
                        accountEmail = email,
                        availability = availability,
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _listingError.value =
                        e.message ?: "Unable to update listing"
                }
            }
        }

        fun deleteListing(propertyId: String) {
            if (_deletingPropertyId.value != null) return
            val email = sessionManager.currentSession.value?.email
            if (email.isNullOrBlank()) {
                _listingError.value = "Please sign in"
                return
            }
            _deletingPropertyId.value = propertyId
            _listingError.value = null

            viewModelScope.launch {
                try {
                    propertyRepository.deletePropertyListing(
                        propertyId = propertyId,
                        accountEmail = email,
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _listingError.value =
                        e.message ?: "Unable to remove listing"
                } finally {
                    _deletingPropertyId.value = null
                }
            }
        }
    }
