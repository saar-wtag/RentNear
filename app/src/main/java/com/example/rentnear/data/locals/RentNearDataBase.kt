package com.example.rentnear.data.locals

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AccountEntity::class],
    exportSchema = false,
    version = 1
)
abstract class RentNearDataBase : RoomDatabase() {
    abstract val accountDao: AccountDao
}
