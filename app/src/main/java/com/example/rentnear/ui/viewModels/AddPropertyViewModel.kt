package com.example.rentnear.ui.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.ui.states.AddPropertyState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
                    errorMessage = null,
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


}