package com.example.rentnear.data.locals.property

import android.util.Log
import com.example.rentnear.data.locals.AccountDao
import com.example.rentnear.utils.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class PropertyRepository @Inject constructor(
    private  val api: propertyApi,
    private  val dao: PropertyDao,
    private val accountDao: AccountDao,
    private val favouritedao: FavouriteDao
){
    // Properties Entity
    val properties: Flow<List<PropertyEntity>> = dao.observeAll()
    fun singleProperty(id:String): Flow<PropertyEntity>{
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

    // fetch all the favourite propertiesIds
    suspend fun  favourites(accountId:String): Flow<List<String>>{
       return  favouritedao.observeIds(accountId)
    }

    // fetch favourite property along with object > specific to Account
    suspend fun favouriteProperties(accountEmail: String): Flow<List<PropertyEntity>>{
        val user = accountDao.findByEmail(accountEmail)

        if (user == null){
            Log.d("favourite", "User not found")
            return emptyFlow()
        }

        return favouritedao.observeFavouriteProperties(user?.id as String)
    }

    // toggle favourite property
    suspend fun toggleFavouriteProperty(propertyId: String, accountId: String?): Boolean {
        if (accountId.isNullOrEmpty()) return false

        Log.d("favourite", "Entered repository.toggleFavouriteProperty() --> accountID: ${accountId}, ProperId: ${propertyId}")

        return favouritedao.toggle(accountId, propertyId)
    }

}