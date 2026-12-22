package com.example.rentnear.data.remote.mapbox

data class LocationSate (
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)