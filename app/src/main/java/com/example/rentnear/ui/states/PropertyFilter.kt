package com.example.rentnear.ui.states

data class PropertyFilter(
    val propertyType: String = "All",
    val minPrice: Int? = null,
    val maxPrice: Int? = null,
    val location: String = "",
    val minBedrooms: Int = 1,
    val maxBedrooms: Int? = null,
    val minBathrooms: Int? = null,
    val facilities: List<String> = emptyList(),
    val minArea: Int? = null,
    val maxArea: Int? = null,
    val availability: String = "AVAILABLE",
)
