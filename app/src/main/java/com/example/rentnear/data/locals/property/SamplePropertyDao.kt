package com.example.rentnear.data.locals.property

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PropertyDao {
    @Query("SELECT * FROM properties ORDER BY title COLLATE NOCASE, id")
    abstract fun observeAll(): Flow<List<PropertyEntity>>

    @Query("SELECT Exists(SELECT 1 FROM properties)")
    abstract suspend fun hasProperties(): Boolean

    @Query("SELECT * FROM properties where id = :id")
    abstract fun SingleProperty(id: String): Flow<PropertyEntity>

    @Query("DELETE From properties")
    abstract suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertProperty(property: PropertyEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAll(properties: List<PropertyEntity>)

    // user specific query
    @Query("SELECT * FROM properties where ownerId = :accountId and listingStatus = 'active' ORDER BY createdAt DESC")
    abstract suspend fun observeMyListisng(accountId: Int): Flow<List<PropertyEntity>>
}
