package com.example.rentnear.data.locals.property

import androidx.room.Entity

@Entity(
    tableName = "favourites",
    primaryKeys = ["accountId", "propertyId"]
)
data class FavouriteEntity(
    val accountId: String,
    val propertyId: String
)
