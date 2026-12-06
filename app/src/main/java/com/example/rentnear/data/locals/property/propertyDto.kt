package com.example.rentnear.data.locals.property

import kotlinx.serialization.Serializable

@Serializable
data class ExpensesDto(
    val monthlyServiceCharge: Int,
    val monthlyUtilitiesEstimate: Int,
    val monthlyParkingFee: Int,
    val securityDeposit: Int
)

@Serializable
data class PropertyDto(

    val id: String,

    val title: String,

    val description: String,

    val area: String,

    val address: String,

    val latitude: Double,

    val longitude: Double,

    val propertyType: String,

    val bedrooms: Int,

    val bathrooms: Int,

    val floorAreaSqFt: Int,

    val monthlyRent: Int,

    val expenses: ExpensesDto,

    val facilities: List<String>,

    val availability: String,

    val imageUrls: List<String>,

    val videoUrl: String?,

    val createdAt: String,

    val updatedAt: String
)

@Serializable
data class propertyResponse(
    val schemaVersion:Int,
    val listings: List<PropertyDto>
)
