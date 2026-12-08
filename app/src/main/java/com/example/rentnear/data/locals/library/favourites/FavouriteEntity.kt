package com.example.rentnear.data.locals.property

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.rentnear.data.locals.AccountEntity

@Entity(
    tableName = "favourites",
    primaryKeys = ["accountId", "propertyId"],
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["email"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FavouriteEntity(
    val accountId: String,
    val propertyId: String
)
