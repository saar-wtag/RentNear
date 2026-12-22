package com.example.rentnear.ui.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.property.ExpensesEntity
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.ui.addproperty.utils.savePropertyImages
import com.example.rentnear.ui.states.AddPropertyState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject


@HiltViewModel
class AddPropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
): ViewModel(){
    private val _state = MutableStateFlow(AddPropertyState())
    val state = _state.asStateFlow()

    fun updateState(
        change: (AddPropertyState) -> AddPropertyState
    ) {
        _state.update { current ->
            if (current.isSaving) {
                current
            } else {
                change(current).copy(
                    titleError = null,
                    areaError = null,
                    addressError = null,
                    monthlyRentError = null,
                    floorAreaError = null,
                    locationError = null,
                    generalError = null,
                    isSaved = false
                )
            }
        }
    }

    fun addImages(images: List<String>) {
        updateState { current ->
            current.copy(
                images = (current.images + images).distinct()
            )
        }
    }

    fun remoteImage(image: String){
        updateState { current ->
            current.copy(
                images = current.images.filter { it != image }
            )
        }
    }

    fun clearSaveSuccess() {
        _state.update {
            it.copy(isSaved = false)
        }
    }

    fun toggleFacility(facility: String) {
        updateState { current ->
            val updatedFacilities =
                if (facility in current.facilities) {
                    current.facilities - facility
                } else {
                    current.facilities + facility
                }

            current.copy(
                facilities = updatedFacilities
            )
        }
    }

    fun saveProperty(){
        val current = _state.value
        if(current.isSaving) return

        val accountEmail = sessionManager.currentSession
            .value?.email

        if (accountEmail.isNullOrBlank()) {
            _state.update {
                it.copy(
                    generalError = "Please sign in to add a property"
                )
            }
            return
        }

        val titleError = if (current.title.isBlank()) "Enter a property title" else null
        val areaError = if (current.area.isBlank()) "Enter the property area" else null
        val addressError = if (current.address.isBlank()) "Enter the property address" else null
        val rentVal = current.monthlyRent.toIntOrNull() ?: 0
        val monthlyRentError = if (rentVal <= 0) "Enter a valid monthly rent" else null
        val floorVal = current.floorAreaSqFt.toIntOrNull() ?: 0
        val floorAreaError = if (floorVal <= 0) "Enter a valid property size" else null
        val locationError = if (current.selectedLocation == null) "Select a property location on the map" else null

        if (titleError != null || areaError != null || addressError != null || monthlyRentError != null || floorAreaError != null || locationError != null) {
            _state.update {
                it.copy(
                    titleError = titleError,
                    areaError = areaError,
                    addressError = addressError,
                    monthlyRentError = monthlyRentError,
                    floorAreaError = floorAreaError,
                    locationError = locationError,
                    generalError = "Please fix the errors above"
                )
            }
            return
        }

        val location = current.selectedLocation ?: return
        val propertyId = "local-${UUID.randomUUID()}"
        _state.update {
            it.copy(
                isSaving = true,
                generalError = null
            )
        }

        viewModelScope.launch {
            try {
                val savedImages = savePropertyImages(
                    context = context,
                    propertyId = propertyId,
                    images = current.images
                )

                val expenses = ExpensesEntity(
                    monthlyServiceCharge = current.serviceCharge.toIntOrNull() ?: 0,
                    monthlyUtilitiesEstimate = current.utilities.toIntOrNull() ?: 0,
                    monthlyParkingFee = current.parkingFee.toIntOrNull() ?: 0,
                    securityDeposit = current.securityDeposit.toIntOrNull() ?: 0
                )

                val property = PropertyEntity(
                    id = propertyId,
                    title = current.title.trim(),
                    description = current.description.trim(),
                    area = current.area.trim(),
                    address = current.address.trim(),
                    latitude = location.latitude(),
                    longitude = location.longitude(),
                    propertyType = current.propertyType,
                    bedrooms = current.bedrooms,
                    bathrooms = current.bathrooms,
                    floorAreaSqFt = current.floorAreaSqFt.toInt(),
                    monthlyRent = current.monthlyRent.toInt(),
                    expenses = expenses,
                    facilities = current.facilities,
                    availability = "AVAILABLE",
                    imageUrls = savedImages,
                    videoUrl = null,
                )
                propertyRepository.addProperty(
                    property = property,
                    accountEmail = accountEmail
                )
                _state.value = AddPropertyState(
                    isSaved = true
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        generalError = e.message
                    )
                }
            } finally {
                _state.update {
                    it.copy(
                        isSaving = false
                    )
                }
            }
        }
    }
}
