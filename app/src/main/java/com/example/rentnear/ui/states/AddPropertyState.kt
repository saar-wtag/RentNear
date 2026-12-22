package com.example.rentnear.ui.states

import com.mapbox.geojson.Point

data class AddPropertyState(
    val title: String = "",
    val description: String = "",
    val area: String = "",
    val address: String = "",
    val propertyType: String = "APARTMENT",
    val bedrooms: Int = 1,
    val bathrooms: Int = 1,
    val floorAreaSqFt: String = "",
    val monthlyRent: String = "",
    val serviceCharge: String = "",
    val utilities: String = "",
    val parkingFee: String = "",
    val securityDeposit: String = "",
    val images: List<String> = emptyList(),
    val selectedLocation: Point? = null,
    val facilities: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val titleError: String? = null,
    val areaError: String? = null,
    val addressError: String? = null,
    val monthlyRentError: String? = null,
    val floorAreaError: String? = null,
    val locationError: String? = null,
    val generalError: String? = null,
    val isLoadingEdit: Boolean = false,
    val editReady: Boolean = false,
)
