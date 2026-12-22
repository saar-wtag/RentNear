package com.example.rentnear.data.remote

import kotlinx.serialization.SerialName
import retrofit2.http.GET
import retrofit2.http.Query
import kotlinx.serialization.Serializable
@Serializable
data class GeocodingResponse(
    val features: List<GeocodingFeature> = emptyList()
)

@Serializable
data class GeocodingFeature(
    val properties: GeocodingProperties
)

@Serializable
data class GeocodingProperties(

    val name: String? = null,

    @SerialName("full_address")
    val fullAddress: String? = null,

    @SerialName("place_formatted")
    val placeFormatted: String? = null,

    @SerialName("feature_type")
    val featureType: String? = null
)


interface  MapBoxApi{
    @GET("search/geocode/v6/reverse")
    suspend fun address(
        @Query("longitude") longitude: Double,
        @Query("latitude") latitude: Double,
        @Query("access_token") accessToken: String,
    ):GeocodingResponse
}