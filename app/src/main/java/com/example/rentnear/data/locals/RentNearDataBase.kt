package com.example.rentnear.data.locals

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import com.example.rentnear.data.locals.property.FavouriteDao
import com.example.rentnear.data.locals.property.FavouriteEntity
import com.example.rentnear.data.locals.property.SamplePropertyDao
import com.example.rentnear.data.locals.property.SamplePropertyEntity
import com.example.rentnear.utils.PropertyListConverter

@Database(
    entities = [AccountEntity::class, SamplePropertyEntity::class, FavouriteEntity::class],
    exportSchema = true,
    version = 3,
)
@TypeConverters(PropertyListConverter::class)
abstract class RentNearDataBase : RoomDatabase() {
    abstract val accountDao: AccountDao
    abstract  val samplePropertyDao: SamplePropertyDao
    abstract  val favouriteDao: FavouriteDao
}
