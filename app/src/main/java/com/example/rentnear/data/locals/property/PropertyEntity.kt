package com.example.rentnear.data.locals.property

import androidx.room.PrimaryKey

data class FavouriteEntity(
    @PrimaryKey
    val accountId:String,
    @PrimaryKey
    val propertyId:String
)
