package com.example.rentnear.ui.map.components

import com.mapbox.geojson.Point
import com.mapbox.maps.CoordinateBounds


enum class SearchMode{
    ALL,
    RADIUS,
    AREA
}


data class MapSearch(
    val searchMode:SearchMode = SearchMode.ALL,
    val searchCenter: Point? = null,
    val radiusKm: Int = 3,
    val bounds: CoordinateBounds? = null,
){
    val isRadiusActive: Boolean
        get() = searchMode == SearchMode.RADIUS && searchCenter != null
}