package com.example.rentnear.data.locals.property

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "properties"
)
data class SamplePropertyEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val area: String,
    val address:String,
    val latitude: Double,
    val longitude: Double,
    val propertyType: String,
    val bedrooms: Int,
    val bathrooms: Int,
    val floorAreaSqFt: Int,
    val monthlyRent: Int,
    @Embedded(prefix = "expense_")
    val expenses: ExpensesEntity,
    val facilities: List<String>,
    val availability: String,
    val imageUrls: List<String>,
    val videoUrl: String?,
    val createdAt: String,
    val updatedAt: String
)

data class ExpensesEntity(

    val monthlyServiceCharge: Int,

    val monthlyUtilitiesEstimate: Int,

    val monthlyParkingFee: Int,

    val securityDeposit: Int

)