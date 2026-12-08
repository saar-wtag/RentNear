package com.example.rentnear.data.locals.property

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow



@Entity(tableName = "favourites",
    primaryKeys = ["accountId", "propertyId"])
@Dao
interface FavouriteDao{
    @Query("SELECT propertyId FROM favourites where accountId = :accountId")
    abstract fun observeIds(accountId: String): Flow<List<String>>

    @Query(
        "SELECT p.* from properties p INNER JOIN favourites f ON p.id = f.propertyId where f.accountId = :accountId"
    )
    abstract fun observeFavouriteProperties(accountId: String): Flow<List<PropertyEntity>>
    @Insert
    abstract suspend fun insert(favourite: FavouriteEntity)

    @Query("DELETE From favourites where accountId = :accountId AND propertyId = :propertyId")
    abstract suspend fun delete(
        accountId: String,
        propertyId: String?
    )
    @Transaction
    suspend fun toggle(accountId: String, propertyId: String?): Boolean {
        if (propertyId == null) return false
        val exists = isFavourite(accountId, propertyId)
        return if (exists) {
            delete(accountId, propertyId)
            false
        } else {
            insert(FavouriteEntity(accountId, propertyId))
            true
        }
    }

    @Query("SELECT EXISTS (SELECT 1 FROM favourites WHERE accountId = :accountId AND propertyId = :propertyId)")
    suspend fun isFavourite(accountId: String, propertyId: String?): Boolean
}