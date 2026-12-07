package com.example.rentnear.ui.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.data.locals.property.SamplePropertyEntity
import com.example.rentnear.ui.states.PropertyState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository
): ViewModel(){
    private val _searchQuery = MutableStateFlow("")
    val searchQuery= _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()


    // observe all the properties
    // viewModel --> repo
    private val properties  = propertyRepository.properties

    val propertyState: StateFlow<PropertyState> = combine(
        searchQuery,
        properties,
        isRefreshing,
         _error
    ){ searchQuery, properties, refreshing, error->
        PropertyState(
            properties = properties.filter {
                it.title.contains(searchQuery, ignoreCase = true)
                it.description.contains(searchQuery, ignoreCase = true)
                it.address.contains(searchQuery, ignoreCase = true)
                it.propertyType.contains(searchQuery, ignoreCase = true)
            },
            searchQuery = searchQuery,
            isLoading = properties.isEmpty() && refreshing,
            isRefreshing = refreshing,
            error = error
        )
    }.catch {
        emit(
            PropertyState(
                searchQuery = _searchQuery.value,
                isLoading = false,
                error = it.message
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PropertyState()
    )
    init {
        refreshProperties()
    }

    // fetch from the api
    fun refreshProperties(){
        if(_isRefreshing.value){
            return
        }
        _isRefreshing.value = true
        viewModelScope.launch{
           try {
               propertyRepository.refreshAll()
               _isRefreshing.value = false
           }catch (e: Exception){
               _isRefreshing.value = false
                _error.value = "Unable to laod properties"
           }
        }
    }

    }
