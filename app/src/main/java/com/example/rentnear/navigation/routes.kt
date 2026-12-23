package com.example.rentnear.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class NavBarRoutes {
    @Serializable
    data object Discover : NavBarRoutes()

    @Serializable
    data object Map : NavBarRoutes()

    @Serializable
    data object Add : NavBarRoutes()

    @Serializable
    data object Library : NavBarRoutes()
}

@Serializable
data object ProfileRoute

@Serializable
data class DraftRoute(val draftId: String)

@Serializable
data class DetailsRoute(val propertyId: String)

@Serializable
data class EditPropertyRoute(
    val propertyId: String
)
