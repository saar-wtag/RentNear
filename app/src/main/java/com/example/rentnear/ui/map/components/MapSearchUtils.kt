package com.example.rentnear.ui.map.components
import com.mapbox.geojson.Point
import com.mapbox.geojson.Polygon
import com.mapbox.turf.TurfConstants
import com.mapbox.turf.TurfTransformation

fun createRadiusCircle(
    center: Point,
    radiusKm: Int
): Polygon? {
    if (radiusKm <= 0) return null

    return TurfTransformation.circle(
        center,
        radiusKm.toDouble(),
        64,
        TurfConstants.UNIT_KILOMETERS
    )
}