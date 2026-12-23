package com.example.rentnear.data.locals

import androidx.room.Database
import androidx.room.AutoMigration
import com.example.rentnear.data.locals.library.draft.DraftEntity
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.rentnear.data.locals.account.AccountDao
import com.example.rentnear.data.locals.account.AccountEntity
import com.example.rentnear.data.locals.library.draft.DraftDao
import com.example.rentnear.data.locals.library.favourites.FavouriteDao
import com.example.rentnear.data.locals.library.favourites.FavouriteEntity
import com.example.rentnear.data.locals.property.PropertyDao
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.utils.PropertyListConverter

@Database(
    entities = [AccountEntity::class, PropertyEntity::class, FavouriteEntity::class, DraftEntity::class],
    exportSchema = true,
    version = 11,
    autoMigrations = [AutoMigration(from = 10, to = 11)],
)
@TypeConverters(PropertyListConverter::class)
abstract class RentNearDataBase : RoomDatabase() {
    abstract val accountDao: AccountDao
    abstract val propertyDao: PropertyDao
    abstract val favouriteDao: FavouriteDao
    abstract val draftDao: DraftDao
}
