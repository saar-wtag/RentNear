package com.example.rentnear.ui.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.ui.states.PropertyFilter
import com.example.rentnear.ui.states.PropertyState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.filter

@HiltViewModel
class PropertyViewModel
    @Inject
    constructor(
        private val propertyRepository: PropertyRepository,
        private val sessionManager: SessionManager,
    ) : ViewModel() {
        private val _searchQuery = MutableStateFlow("")
        val searchQuery = _searchQuery.asStateFlow()
        private val _isRefreshing = MutableStateFlow(false)
        val isRefreshing = _isRefreshing.asStateFlow()
        private val _error = MutableStateFlow<String?>(null)
        val error = _error.asStateFlow()

        private val _filters = MutableStateFlow(PropertyFilter())
        val filters = _filters.asStateFlow()

        // observe all the properties
        // viewModel --> repo
        private val properties = propertyRepository.properties
        val propertyState: StateFlow<PropertyState> =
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
        ): Boolean =
            (
                (
                    filters.propertyType == "All" ||
                        property.propertyType.equals(filters.propertyType, ignoreCase = true) &&
                        (filters.minPrice == null || property.monthlyRent >= filters.minPrice) &&
                        (filters.maxPrice == null || property.monthlyRent <= filters.maxPrice) &&
                        (filters.minBedrooms == null || property.bedrooms >= filters.minBedrooms) &&
                        (filters.maxBedrooms == null || property.bedrooms <= filters.maxBedrooms) &&
                        (filters.minBathrooms == null || property.bathrooms >= filters.minBathrooms) &&
                        (filters.facilities.isEmpty() || filters.facilities.all { facility -> property.facilities.contains(facility) }) &&
                        (filters.location.isEmpty() || property.address.contains(filters.location, ignoreCase = true))
                )
            )

        // FAVOURITE IDS
        val favouriteIds: StateFlow<List<String>> =
            sessionManager.currentSession
                .flatMapLatest { session ->
                    val email = session?.email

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

        init {
            refreshProperties()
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
            viewModelScope.launch {
                try {
                    propertyRepository.refreshAll()
                    _isRefreshing.value = false
                } catch (e: Exception) {
                    _isRefreshing.value = false
                    _error.value = "Unable to laod properties"
                }
            }
        }

        // favourite properties
        fun favouriteIds(accoundId: String) {
            viewModelScope.launch {
                try {
                    propertyRepository.favourites(accoundId)
                } catch (e: Exception) {
                    _error.value = "Unable to load favourite properties"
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
    }
