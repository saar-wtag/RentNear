package com.example.rentnear.ui.states
import com.example.rentnear.data.locals.property.SamplePropertyEntity
import kotlinx.coroutines.flow.Flow

data class PropertyState(
    val properties: List<SamplePropertyEntity> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null
)
