package com.example.rentnear.ui.states

import com.example.rentnear.data.locals.property.PropertyEntity

data class PropertyDetailsState (
    val property: PropertyEntity? = null,
    val isLoading: Boolean = true,
    val error:String? = null,
    val notFound: Boolean? = false
)