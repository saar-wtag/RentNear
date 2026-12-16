package com.example.rentnear.ui.viewModels

import android.telecom.Call
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.navigation.DetailsRoute
import com.example.rentnear.ui.states.PropertyDetailsState
import com.example.rentnear.ui.states.PropertyState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class PropertyDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
   private val propertyRepository: PropertyRepository
): ViewModel() {

    // access the id from the route
    private val route   = savedStateHandle.toRoute<DetailsRoute>()
    private val propertyId = route.propertyId


    val propertyDetailState: StateFlow<PropertyDetailsState> =
        propertyRepository.singleProperty(propertyId)
            .map { entity ->

                    PropertyDetailsState(
                        property = entity,
                        isLoading = false,
                        error = null
                    )
                }.catch{ e ->
                  emit(  PropertyDetailsState(
                        property = null,
                        isLoading = false,
                        error = e.message
                    ))
                }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = PropertyDetailsState(
                    isLoading = true
            )
        )
}