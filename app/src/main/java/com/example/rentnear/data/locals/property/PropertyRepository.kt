package com.example.rentnear.data.locals.property

import com.example.rentnear.utils.toEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PropertyRepository @Inject constructor(
    private  val api: propertyApi,
    private  val dao: SamplePropertyDao
){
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
}