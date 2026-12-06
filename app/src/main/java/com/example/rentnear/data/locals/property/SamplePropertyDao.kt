package com.example.rentnear.data.locals.property

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SamplePropertyDao{

    @Query("SELECT * FROM properties ORDER BY title COLLATE NOCASE, id")
    abstract fun observeAll(): Flow<List<SamplePropertyEntity>>

    @Query("SELECT Exists(SELECT 1 FROM properties)")
    abstract suspend  fun hasProperties(): Boolean

    @Query("SELECT * FROM properties where id = :id")
    abstract  fun SingleProperty(id: String): Flow<SamplePropertyEntity>

    @Query("DELETE From properties")
    abstract  suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertProperty(property: SamplePropertyEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAll(properties: List<SamplePropertyEntity>)

}