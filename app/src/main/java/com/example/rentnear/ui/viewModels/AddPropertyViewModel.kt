package com.example.rentnear.ui.viewModels

import android.content.Context
import android.graphics.Point
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.library.drafts.DraftRepository
import com.example.rentnear.data.locals.library.draft.DraftEntity
import com.example.rentnear.data.locals.property.ExpensesEntity
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.data.locals.property.currentUtcIsoString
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
class AddPropertyViewModel
    @Inject
    constructor(
        private val propertyRepository: PropertyRepository,
        private val draftRepository: DraftRepository,
        private val sessionManager: SessionManager,
        @ApplicationContext private val context: Context,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
    private val editingPropertyId: String? =
        savedStateHandle.get<String>("propertyId")

    private val editingDraftId: String? =
        savedStateHandle.get<String>("draftId")

    val isEditing: Boolean =
        editingPropertyId != null

    val isContinuingDraft: Boolean =
        editingDraftId != null

    val isLoadingExistingForm: Boolean =
        isEditing || isContinuingDraft

    private var originalProperty: PropertyEntity? = null

    private var originalDraft: DraftEntity? = null

    private val _state = MutableStateFlow(
        AddPropertyState(
            isLoadingEdit = isLoadingExistingForm,
        )
    )

    val state = _state.asStateFlow()

    init {
        when {
            editingPropertyId != null -> {
                loadPropertyForEdit(editingPropertyId)
            }

            editingDraftId != null -> {
                loadDraft(editingDraftId)
            }
        }
    }

    private fun loadDraft(
        draftId: String,
    ) {
        viewModelScope.launch {

            try {
                val email = sessionManager.currentSession
                    .value
                    ?.email
                    ?: error("Please sign in")

                val draft = draftRepository.getDraft(
                    draftId = draftId,
                    email = email,
                )

                originalDraft = draft

                val location = if (
                    draft.latitude != null &&
                    draft.longitude != null
                ) {
                    com.mapbox.geojson.Point.fromLngLat(
                        draft.longitude,
                        draft.latitude,
                    )
                } else {
                    null
                }

                _state.value = AddPropertyState(
                    title = draft.title,
                    description = draft.description,
                    area = draft.area,
                    address = draft.address,

                    propertyType = draft.propertyType,

                    bedrooms = draft.bedrooms,
                    bathrooms = draft.bathrooms,

                    monthlyRent = draft.monthlyRent,
                    floorAreaSqFt = draft.floorAreaSqFt,

                    serviceCharge = draft.serviceCharge,
                    utilities = draft.utilities,
                    parkingFee = draft.parkingFee,
                    securityDeposit = draft.securityDeposit,

                    facilities = draft.facilities,
                    images = draft.images,

                    selectedLocation = location,

                    isLoadingEdit = false,
                    editReady = true,
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _state.update {
                    it.copy(
                        isLoadingEdit = false,
                        editReady = false,
                        generalError =
                            e.message ?: "Unable to load draft",
                    )
                }
            }
        }
    }



        private fun loadPropertyForEdit(propertyId: String) {
            viewModelScope.launch {
                try {
                    val email =
                        sessionManager.currentSession
                            .value
                            ?.email
                            ?: throw IllegalStateException("Please sign in")

                    val property =
                        propertyRepository.getMyProperty(
                            propertyId = propertyId,
                            accountEmail = email,
                        )

                    originalProperty = property

                    _state.value =
                        AddPropertyState(
                            title = property.title,
                            description = property.description,
                            area = property.area,
                            address = property.address,
                            selectedLocation =
                                com.mapbox.geojson.Point.fromLngLat(
                                    property.longitude,
                                    property.latitude,
                                ),
                            propertyType = property.propertyType,
                            bedrooms = property.bedrooms,
                            bathrooms = property.bathrooms,
                            monthlyRent = property.monthlyRent.toString(),
                            floorAreaSqFt = property.floorAreaSqFt.toString(),
                            serviceCharge =
                                property.expenses.monthlyServiceCharge.toString(),
                            utilities =
                                property.expenses.monthlyUtilitiesEstimate.toString(),
                            parkingFee =
                                property.expenses.monthlyParkingFee.toString(),
                            securityDeposit =
                                property.expenses.securityDeposit.toString(),
                            facilities = property.facilities,
                            images = property.imageUrls,
                            isLoadingEdit = false,
                            editReady = true,
                        )
                } catch (e: CancellationException) {
                    throw e
                }
                catch (e: Exception) {
                    _state.update {
                        it.copy(
                            isLoadingEdit = false,
                            editReady = false,
                            generalError = e.message ?: "Unable to load property",
                        )
                    }
                }
            }
        }

    fun clearDraftSuccess() {
        _state.update { it.copy(isDraftSaved = false) }
    }

    fun saveDraft() {
        val form = _state.value
        if (isEditing || form.isSaving || form.isSavingDraft || form.isLoadingEdit) return
        if (isContinuingDraft && !form.editReady) return
        val email = sessionManager.currentSession.value?.email
        if (email.isNullOrBlank()) {
            _state.update { it.copy(generalError = "Please sign in to save a draft") }
            return
        }
        if (!hasDraftContent(form)) {
            _state.update { it.copy(generalError = "Add some details before saving a draft") }
            return
        }

        _state.update { it.copy(isSavingDraft = true, generalError = null) }
        viewModelScope.launch {
            try {
                val base = originalDraft ?: DraftEntity(ownerId = 0) // Repository sets the signed-in owner.
                val draft = base.copy(
                    title = form.title,
                    description = form.description,
                    area = form.area,
                    address = form.address,
                    propertyType = form.propertyType,
                    bedrooms = form.bedrooms,
                    bathrooms = form.bathrooms,
                    monthlyRent = form.monthlyRent,
                    floorAreaSqFt = form.floorAreaSqFt,
                    serviceCharge = form.serviceCharge,
                    utilities = form.utilities,
                    parkingFee = form.parkingFee,
                    securityDeposit = form.securityDeposit,
                    latitude = form.selectedLocation?.latitude(),
                    longitude = form.selectedLocation?.longitude(),
                    facilities = form.facilities,
                    images = preparePropertyImages(
                        "${base.id}/${UUID.randomUUID()}",
                        form.images,
                        base.images,
                    ),
                )
                draftRepository.saveDraft(draft, email, isContinuingDraft)
                if (isContinuingDraft) {
                    originalDraft = draft
                    _state.value = form.copy(images = draft.images, isDraftSaved = true, generalError = null)
                } else {
                    _state.value = AddPropertyState(isDraftSaved = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isSavingDraft = false, generalError = "Unable to save draft. Please try again.") }
            }
        }
    }

    private fun hasDraftContent(
        current: AddPropertyState,
    ): Boolean {
        return current.title.isNotBlank() ||
                current.description.isNotBlank() ||
                current.area.isNotBlank() ||
                current.address.isNotBlank() ||
                current.monthlyRent.isNotBlank() ||
                current.floorAreaSqFt.isNotBlank() ||
                current.images.isNotEmpty() ||
                current.facilities.isNotEmpty() ||
                current.selectedLocation != null ||
                current.serviceCharge.isNotBlank() ||
                current.utilities.isNotBlank() ||
                current.parkingFee.isNotBlank() ||
                current.securityDeposit.isNotBlank() ||
                current.propertyType != "APARTMENT" ||
                current.bedrooms != 1 ||
                current.bathrooms != 1
    }

    fun updateState(
        change: (AddPropertyState) -> AddPropertyState,
    ) {
        _state.update { current ->

            if (
                current.isSaving ||
                current.isSavingDraft ||
                current.isLoadingEdit
            ) {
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

                    isSaved = false,
                    isDraftSaved = false,
                )
            }
        }
    }
        fun addImages(images: List<String>) {
            updateState { current ->
                current.copy(
                    images = (current.images + images).distinct(),
                )
            }
        }

        fun removeImage(image: String) {
            updateState { current ->
                current.copy(
                    images = current.images.filter { it != image },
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
                    facilities = updatedFacilities,
                )
            }
        }

        fun saveProperty() {
            val current = _state.value

            if (current.isSaving || current.isSavingDraft || current.isLoadingEdit) return
            if (isLoadingExistingForm && !current.editReady) return

            val accountEmail =
                sessionManager.currentSession
                    .value
                    ?.email
            if (accountEmail.isNullOrBlank()) {
                _state.update {
                    it.copy(
                        generalError = "Please sign in to add a property",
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

            if (titleError != null || areaError != null || addressError != null || monthlyRentError != null || floorAreaError != null ||
                locationError != null
            ) {
                _state.update {
                    it.copy(
                        titleError = titleError,
                        areaError = areaError,
                        addressError = addressError,
                        monthlyRentError = monthlyRentError,
                        floorAreaError = floorAreaError,
                        locationError = locationError,
                        generalError = "Please fix the errors above",
                    )
                }
                return
            }

            val location = current.selectedLocation ?: return
            val propertyId =
                editingPropertyId
                    ?: "local-${UUID.randomUUID()}"
            _state.update {
                it.copy(
                    isSaving = true,
                    generalError = null,
                )
            }

            viewModelScope.launch {
                try {
                    val savedImages =
                        preparePropertyImages(
                            propertyId = propertyId,
                            images = current.images,
                        )

                    val expenses =
                        ExpensesEntity(
                            monthlyServiceCharge = current.serviceCharge.toIntOrNull() ?: 0,
                            monthlyUtilitiesEstimate = current.utilities.toIntOrNull() ?: 0,
                            monthlyParkingFee = current.parkingFee.toIntOrNull() ?: 0,
                            securityDeposit = current.securityDeposit.toIntOrNull() ?: 0,
                        )

                    val property = PropertyEntity(
                        id = propertyId,
                        ownerId = originalProperty?.ownerId,
                        title = current.title.trim(),
                        description = current.description.trim(),
                        area = current.area.trim(),
                        address = current.address.trim(),
                        latitude = location.latitude(),
                        longitude = location.longitude(),
                        propertyType = current.propertyType,
                        bedrooms = current.bedrooms,
                        bathrooms = current.bathrooms,
                        floorAreaSqFt = floorVal,
                        monthlyRent = rentVal,
                        expenses = expenses,
                        facilities = current.facilities,
                        availability = originalProperty?.availability
                            ?: "AVAILABLE",
                        imageUrls = savedImages,
                        videoUrl = originalProperty?.videoUrl,
                        createdAt = originalProperty?.createdAt
                            ?: currentUtcIsoString(),
                        updatedAt = currentUtcIsoString(),
                    )
                    if (isEditing) {
                        propertyRepository.updateMyProperty(
                            property = property,
                            accountEmail = accountEmail,
                        )
                        _state.update {
                            it.copy(isSaved = true)
                        }
                    } else {
                        if (editingDraftId != null) {
                            draftRepository.publishDraft(editingDraftId, property, accountEmail)
                        } else {
                            propertyRepository.addProperty(property, accountEmail)
                        }
                        _state.value =
                            AddPropertyState(
                                isSaved = true,
                            )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _state.update {
                        it.copy(
                            generalError = e.message,
                        )
                    }
                } finally {
                    _state.update {
                        it.copy(
                            isSaving = false,
                        )
                    }
                }
            }
        }

        private suspend fun preparePropertyImages(
            propertyId: String,
            images: List<String>,
            existingImages: List<String> = originalProperty?.imageUrls.orEmpty(),
        ): List<String> {

            val newImages =
                images
                    .filter { it !in existingImages }
                    .distinct()

            if (newImages.isEmpty()) {
                return images
            }

            val destinationId =
                if (isEditing) {
                    "$propertyId/${UUID.randomUUID()}"
                } else {
                    propertyId
                }

            val savedNewImages =
                savePropertyImages(
                    context = context,
                    propertyId = destinationId,
                    images = newImages,
                )

            val imageMapping =
                newImages
                    .zip(savedNewImages)
                    .toMap()

            return images.map { image ->
                imageMapping[image] ?: image
            }
        }


    }
