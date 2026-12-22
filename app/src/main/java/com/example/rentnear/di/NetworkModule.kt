package com.example.rentnear.di

import com.example.rentnear.data.locals.property.propertyApi
import com.example.rentnear.data.remote.MapBoxApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private val BASE_RENTNEAR_URL = "https://raw.githubusercontent.com/saar-wtag/rentnear-api/refs/heads/main/"

    @Provides
    @Singleton
    fun provideHttpOkClient(): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .retryOnConnectionFailure(true)
            .build()

    @Provides
    @Singleton
    fun ConvertTojson(): Json {
        val json = Json { ignoreUnknownKeys = true }
        return json
    }

    @Provides
    @Singleton
    fun ProvideRetrofit(
        json: Json,
        client: OkHttpClient,
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit
            .Builder()
            .baseUrl(BASE_RENTNEAR_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun ProvideSampleApi(retrofit: Retrofit): propertyApi = retrofit.create(propertyApi::class.java)

    @Provides
    @Singleton
    @Named("MapboxRetrofit")
    fun ProvideMapBoxService(): Retrofit{

        val json = Json {
            ignoreUnknownKeys = true
        }
        return Retrofit.Builder()
            .baseUrl("https://api.mapbox.com/")
            .addConverterFactory(  json.asConverterFactory(
                "application/json".toMediaType()
            ))
            .build()
    }
    @Provides
    @Singleton
    fun provideGeocodingApi(
        @Named("MapboxRetrofit")
        retrofit: Retrofit
    ): MapBoxApi {
        return retrofit.create(
            MapBoxApi::class.java
        )
    }

    fun provideSessionManager(){
        return
    }

}
