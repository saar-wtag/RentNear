package com.example.rentnear.ui.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.remote.LocationRepository
import com.example.rentnear.data.remote.mapbox.LocationSate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LocationViewModel @Inject constructor(
    private val repository: LocationRepository
) : ViewModel() {
    private val _locationState = MutableStateFlow(LocationSate())
    val locationState = _locationState.asStateFlow()
    var geocodingJob: Job? = null

    fun getAddress(
        latitude: Double,
        longitude: Double,
        accessToken: String,
    ){
        geocodingJob?.cancel()

        geocodingJob = viewModelScope.launch {

            _locationState.update {
                it.copy(
                    latitude = latitude,
                    longitude = longitude,
                    address = "",
                    isLoading = true,
                    error = null
                )
            }

            try {

                val address = repository.getAddress(
                    latitude,
                    longitude,
                    accessToken
                )

                _locationState.update {
                    it.copy(
                        address = address.orEmpty(),
                        isLoading = false,
                        error = if (address == null)
                            "Address not found"
                        else null
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _locationState.update {
                    it.copy(
                        isLoading = false,
                        error = "Unable to retrieve address"
                    )
                }
            }
        }
    }
}