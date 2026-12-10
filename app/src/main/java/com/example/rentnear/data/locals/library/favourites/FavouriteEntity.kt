package com.example.rentnear.data.locals.library.favourites

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.rentnear.data.locals.account.AccountEntity
import com.example.rentnear.data.locals.property.PropertyEntity

@Entity(
    tableName = "favourites",
    primaryKeys = ["accountId", "propertyId"],
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FavouriteEntity(
    val accountId: Int,
    val propertyId: String,
)
