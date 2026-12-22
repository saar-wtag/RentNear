package com.example.rentnear.data.locals

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.rentnear.data.locals.account.AccountDao
import com.example.rentnear.data.locals.account.AccountEntity
import com.example.rentnear.data.locals.library.favourites.FavouriteDao
import com.example.rentnear.data.locals.library.favourites.FavouriteEntity
import com.example.rentnear.data.locals.property.PropertyDao
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.utils.PropertyListConverter

@Database(
    entities = [AccountEntity::class, PropertyEntity::class, FavouriteEntity::class],
    exportSchema = true,
    version = 10,
)
@TypeConverters(PropertyListConverter::class)
abstract class RentNearDataBase : RoomDatabase() {
    abstract val accountDao: AccountDao
    abstract val propertyDao: PropertyDao
    abstract val favouriteDao: FavouriteDao
}
