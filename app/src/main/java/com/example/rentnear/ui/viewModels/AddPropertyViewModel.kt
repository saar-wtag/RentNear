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
import javax.inject.Inject


@HiltViewModel
class AddPropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
): ViewModel(){
    private val _state = MutableStateFlow(AddPropertyState())
    val state = _state.asStateFlow()

}