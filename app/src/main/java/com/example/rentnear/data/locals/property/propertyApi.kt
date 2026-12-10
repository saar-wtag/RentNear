package com.example.rentnear.data.locals.property

import retrofit2.http.GET

interface propertyApi {
    @GET("properties.json")
    suspend fun fetchProperties(): propertyResponse
}
