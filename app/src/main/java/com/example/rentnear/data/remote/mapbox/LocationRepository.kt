package com.example.rentnear.data.remote

import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class LocationRepository @Inject constructor(
    private val api: MapBoxApi
) {
    suspend fun getAddress(
        latitude: Double,
        longitude: Double,
        accessToken: String,
    ): String? {
        val response = api.address(
            latitude = latitude,
            longitude = longitude,
            accessToken = accessToken
        )

        val properties = response.features
            .firstOrNull()
            ?.properties
            ?: return null

        return properties.fullAddress
            ?: listOfNotNull(
                properties.name,
                properties.placeFormatted
            ).joinToString(", ")
                .takeIf { it.isNotBlank() }
    }
}