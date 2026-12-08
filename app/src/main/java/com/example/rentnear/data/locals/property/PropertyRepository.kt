package com.example.rentnear.data.locals.property

import android.util.Log
import com.example.rentnear.utils.toEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PropertyRepository @Inject constructor(
    private  val api: propertyApi,
    private  val dao: SamplePropertyDao,
    private val favouritedao: FavouriteDao
){
    // Properties Entity
    val properties: Flow<List<SamplePropertyEntity>> = dao.observeAll()
    fun singleProperty(id:String): Flow<SamplePropertyEntity>{
        return dao.SingleProperty(id)
    }
    suspend  fun refreshAll(){
        val res =  api.fetchProperties()

        // convert the response to enttuy
        val convertedProperties = res.listings.map {
            it.toEntity()
        }
        // insert the propertiues into roomdatabase
        dao.insertAll(convertedProperties)

    }

    // Favourites Entity

    // fetch all the favourite properties
    suspend fun  favourites(accountId:String): Flow<List<String>>{
       return  favouritedao.observeIds(accountId)
    }

    // toggle favourite property
    suspend fun toggleFavouriteProperty(propertyId: String, accountId: String?): Boolean {
        if (accountId.isNullOrEmpty()) return false

        Log.d("favourite", "Entered repository.toggleFavouriteProperty() --> accountID: ${accountId}, ProperId: ${propertyId}")

        return favouritedao.toggle(accountId, propertyId)
    }

}