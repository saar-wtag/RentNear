package com.example.rentnear.data.locals.property

import android.util.Log
import com.example.rentnear.data.locals.account.AccountDao
import com.example.rentnear.data.locals.account.AccountEntity
import com.example.rentnear.data.locals.library.favourites.FavouriteDao
import com.example.rentnear.ui.library.components.ListingAvailability
import com.example.rentnear.utils.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PropertyRepository
    @Inject
    constructor(
        private val api: propertyApi,
        private val dao: PropertyDao,
        private val accountDao: AccountDao,
        private val favouritedao: FavouriteDao,
    ) {
        // Properties Entity
        val properties: Flow<List<PropertyEntity>> = dao.observeAll()
        fun singleProperty(id: String): Flow<PropertyEntity> = dao.SingleProperty(id)
        suspend fun refreshAll() {
            val res = api.fetchProperties()

            // convert the response to entity
            val convertedProperties =
                res.listings.map {
                    it.toEntity()
                }
            // insert the properties into room database
            dao.insertAll(convertedProperties)
        }


        // fetch all the favourite propertiesIds
        suspend fun favourites(accountEmail: String): Flow<List<String>> {
            val user = accountDao.findByEmail(accountEmail)
            if (user == null) {
                return emptyFlow()
            }
            return favouritedao.observeIds(user.id)
        }

        // fetch favourite property along with object > specific to Account
        suspend fun favouriteProperties(accountEmail: String): Flow<List<PropertyEntity>> {
            val user = accountDao.findByEmail(accountEmail)

            if (user == null) {
                Log.d("favourite", "User not found")
                return emptyFlow()
            }

            return favouritedao.observeFavouriteProperties(user.id)
        }

        // toggle favourite property
        suspend fun toggleFavouriteProperty(
            propertyId: String,
            accountEmail: String?,
        ): Boolean {
            if (accountEmail.isNullOrEmpty()) return false
            val user = accountDao.findByEmail(accountEmail)
            if (user == null) {
                Log.d("favourite", "User not found")
                return false
            }

            Log.d("favourite", "Entered repository.toggleFavouriteProperty() --> accountID (userId): ${user.id}, ProperId: $propertyId")

            return favouritedao.toggle(user.id, propertyId)
        }

    suspend fun obverseMylings(accountEmail: String): Flow<List<PropertyEntity>> {
        val user = accountDao.findByEmail(accountEmail)
        if (user == null) {
            return emptyFlow()
        }
        return dao.observeMyListings(user.id)
    }

    suspend fun addProperty(
        property: PropertyEntity,
        accountEmail: String,
    ) {
        val user = accountDao.findByEmail(accountEmail)
        if (user == null) {
            return
        }
        dao.insertProperty(property.copy(ownerId = user.id))
    }

    suspend fun updatePropertyAvailability(
        propertyId: String,
        accountEmail: String,
        availability: String
    ) {
        require(
            availability == ListingAvailability.AVAILABLE ||
                    availability == ListingAvailability.RENTED
        ) {
            "Invalid property availability"
        }

        val user = accountDao.findByEmail(accountEmail)
            ?: throw IllegalStateException("Account not found")

        val updatedRows = dao.updateAvailability(
            propertyId = propertyId,
            ownerId = user.id,
            availability = availability,
            updatedAt = currentUtcIsoString()
        )

        if (updatedRows == 0) {
            throw IllegalStateException(
                "Unable to update property availability"
            )
        }
    }
    suspend fun getMyProperty(propertyId: String,  accountEmail: String ): PropertyEntity {
        // find the user
        val user = accountDao.findByEmail(accountEmail)
            ?: throw IllegalStateException("Account not found")
        // find the property
        return dao.findOwnedProperty(
            propertyId = propertyId,
            ownerId = user.id
        ) ?: throw IllegalStateException(
            "Property not found"
        )
    }


    suspend fun updateMyProperty(property: PropertyEntity, accountEmail: String) {
        val user = accountDao.findByEmail(accountEmail)
            ?: throw IllegalStateException("Account not found")
        val updatedRows = dao.updateOwnedProperty(
            property = property,
            ownerId = user.id
        )
        if (updatedRows == 0) {
            throw IllegalStateException(
                "Unable to update property"
            )
        }
    }


    suspend fun deletePropertyListing(
        propertyId: String,
        accountEmail: String,
    ){
        val user = accountDao.findByEmail(accountEmail)
            ?: throw IllegalStateException("Account not found")

        val deletedRows = dao.deletePropertyListing(
            propertyId = propertyId,
            ownerId = user.id,
        )
        if (deletedRows == 0) {
            throw IllegalStateException(
                "Unable to remove this listing"
            )
        }

    }
 }
