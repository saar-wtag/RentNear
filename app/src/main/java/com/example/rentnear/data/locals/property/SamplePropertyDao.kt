package com.example.rentnear.data.locals.property

import android.R
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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
    @Query("SELECT * FROM properties where ownerId = :accountId ORDER BY created_at DESC")
    abstract  fun observeMyListings(accountId: Int): Flow<List<PropertyEntity>>

    @Query(
        """
    UPDATE properties SET availability = :availability, updated_at = :updatedAt WHERE id = :propertyId AND ownerId = :ownerId
    """
    )
    abstract suspend fun updateAvailability( propertyId: String, ownerId: Int, availability: String, updatedAt: String ): Int
    @Query("SELECT * FROM properties WHERE id = :propertyId AND ownerId = :ownerId LIMIT 1")
    abstract suspend fun findOwnedProperty(propertyId: String,  ownerId: Int ): PropertyEntity?

    @Update
    abstract suspend fun updatePropertyEntity( property: PropertyEntity): Int

    @Transaction
    open suspend fun updateOwnedProperty( property: PropertyEntity, ownerId: Int ): Int {
        // check if property exists
        val existingProperty = findOwnedProperty(property.id, ownerId) ?: return 0

        // copy the important files first
        val updatedProperty = property.copy(
            ownerId = existingProperty.ownerId,
            createdAt = existingProperty.createdAt,
            updatedAt = currentUtcIsoString(),
            availability = existingProperty.availability,
            videoUrl = existingProperty.videoUrl
        )

        return updatePropertyEntity(updatedProperty)

    }

    @Query("DELETE From properties where id = :propertyId AND ownerId= :ownerId")
    abstract suspend fun deletePropertyListing(
        propertyId: String,
        ownerId: Int
    ): Int
}
