package com.example.rentnear.ui.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.property.PropertyRepository
import com.example.rentnear.ui.states.PropertyState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val sessionManager: SessionManager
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
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.address.contains(searchQuery, ignoreCase = true) ||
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

     // FAVOURITE IDS
    val favouriteIds: StateFlow<List<String>> =
         sessionManager.currentSession.flatMapLatest { session ->
             val email = session?.email

             if(!email.isNullOrEmpty()){
                 propertyRepository.favourites(email)
             }
             else{
                 flowOf(emptyList())
             }

         }.stateIn(
             scope = viewModelScope,
             started = SharingStarted.WhileSubscribed(5000),
             initialValue = emptyList()
         )

    // favourite propertites
    val favouriteProperties = sessionManager.currentSession.flatMapLatest { session ->
        val email = session?.email
        if (!email.isNullOrEmpty()) {
            propertyRepository.favouriteProperties(email)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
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

    // favourite properties
    fun favouriteIds(accoundId:String){

           viewModelScope.launch {
               try {
               propertyRepository.favourites(accoundId)
               }catch (e: Exception){
                   _error.value = "Unable to load favourite properties"
               }
            }
    }

    // toggle favourite property
    fun toggleFavouriteProperty(propertyId: String, accountId: String?, onResult: (Boolean)-> Unit){
        Log.d("favourite", "Entered viewmodel.toggleFavouriteProperty() --> accountID: ${accountId}, ProperId: ${propertyId}")
        viewModelScope.launch {
          try {
             val isAdded =  propertyRepository.toggleFavouriteProperty(propertyId, accountId)
              Log.d("favourite", "isAdded: ${isAdded}")
              onResult(isAdded)
          }
          catch (
              e: Exception
          ){
              _error.value = "Unable to save property to favourites"
          }
        }
    }

    }
