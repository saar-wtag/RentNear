package com.example.rentnear.data.locals.property

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.rentnear.data.locals.account.AccountEntity
import java.time.Instant
@Entity(
    tableName = "properties",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerId"],
            onDelete = ForeignKey.CASCADE
        ),
    ],
    indices = [
        Index(value = ["ownerId"])
    ]
)
data class PropertyEntity(
    @PrimaryKey val id: String,
    val ownerId: Int?  = null,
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
    @Embedded(prefix = "expense_")
    val expenses: ExpensesEntity,
    val facilities: List<String>,
    val availability: String,
    val imageUrls: List<String>,
    val videoUrl: String?,
    val createdAt: String,
    val updatedAt: String,
)
