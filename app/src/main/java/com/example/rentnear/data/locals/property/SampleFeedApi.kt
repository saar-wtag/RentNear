package com.example.rentnear.data.property

import com.example.rentnear.data.locals.property.SamplePropertyEntity
import retrofit2.http.GET

interface SampleFeedApi {
    @GET()
    suspend fun fetchProperties(): SampleFeed
}

data class SampleFeed(
    val listings: List<SamplePropertyEntity>,
)
