package com.example.rentnear.data.locals.library.favourites

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.rentnear.data.locals.property.PropertyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteDao {
    @Query("SELECT propertyId FROM favourites where accountId = :accountId")
    abstract fun observeIds(accountId: Int): Flow<List<String>>

    @Query(
        "SELECT p.* from properties p INNER JOIN favourites f ON p.id = f.propertyId where f.accountId = :accountId",
    )
    abstract fun observeFavouriteProperties(accountId: Int): Flow<List<PropertyEntity>>

    @Insert
    abstract suspend fun insert(favourite: FavouriteEntity)

    @Query("DELETE From favourites where accountId = :accountId AND propertyId = :propertyId")
    abstract suspend fun delete(
        accountId: Int,
        propertyId: String?,
    )

    @Transaction
    suspend fun toggle(
        accountId: Int,
        propertyId: String?,
    ): Boolean {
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
    suspend fun isFavourite(
        accountId: Int,
        propertyId: String?,
    ): Boolean
}
