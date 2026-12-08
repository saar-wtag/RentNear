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
    suspend fun observeIds(accountId: String): Flow<List<String>>

    @Insert
    suspend fun insert(favourite: FavouriteEntity)

    @Query("DELETE From favourites where accountId = :accountId AND propertyId = :propertyId")
    suspend fun delete(
        accountId: String,
        propertyId: String
    )
    @Transaction
    suspend fun toggle(accountId:String, propertyId: String){
        if(isFavourite(accountId, propertyId)){
            delete(accountId, propertyId)
        }else{
            insert(FavouriteEntity(accountId, propertyId))
        }
    }

    @Query("SELECT EXISTS (SELECT 1 FROM favourites WHERE accountId = :accountId AND propertyId = :propertyId)")
    suspend fun isFavourite(accountId: String, propertyId: String): Boolean
}