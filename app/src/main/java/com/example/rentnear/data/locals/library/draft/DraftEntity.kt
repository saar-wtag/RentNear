package com.example.rentnear.data.locals.library.draft


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.rentnear.data.locals.account.AccountEntity
import java.util.UUID

@Entity(
    tableName = "property_drafts",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["ownerId"]),
    ],
)
data class DraftEntity(

    @PrimaryKey
    val id: String = "draft-${UUID.randomUUID()}",
    val ownerId: Int,
    val title: String = "",
    val description: String = "",
    val area: String = "",
    val address: String = "",
    val propertyType: String = "APARTMENT",
    val bedrooms: Int = 1,
    val bathrooms: Int = 1,
    val monthlyRent: String = "",
    val floorAreaSqFt: String = "",
    val serviceCharge: String = "",
    val utilities: String = "",
    val parkingFee: String = "",
    val securityDeposit: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val images: List<String> = emptyList(),
    val facilities: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)