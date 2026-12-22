package com.example.rentnear.ui.states
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.SortType

data class PropertyState(
    val properties: List<PropertyEntity> = emptyList(),
    val searchQuery: String = "",
    val sortType: SortType = SortType.DEFAULT,
    val isLocationAvailable: Boolean = false,
    val filters: PropertyFilter = PropertyFilter(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)
