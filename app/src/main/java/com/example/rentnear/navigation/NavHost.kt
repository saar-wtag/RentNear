package com.example.rentnear.navigation

import com.example.rentnear.ui.discovery.components.PropertyDetailsScreen
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.rentnear.ui.profile.ProfileScreen

val PROFILE_TRANSITION_MS = 260

@Composable
fun RentNearNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavBarRoutes.Discover,
        modifier = Modifier.padding(),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        navItems.forEach { item ->

            composable(route = item.routes::class) {
                rentNearNavigationBar(navController, item)
            }
        }
        composable<ProfileRoute> (
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(PROFILE_TRANSITION_MS))
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(PROFILE_TRANSITION_MS))
            },
        ) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
            )
        }
        composable<DetailsRoute>{ entry ->
            val route: DetailsRoute = entry.toRoute()
            PropertyDetailsScreen(
                propertyId = route.propertyId,
                onBackClick = { navController.popBackStack() },
                onProfileClick = { navController.navigate(ProfileRoute) },
                onMapClick = { d, d1 ->
                    TODO()
                },
                onSaveClick = {
                    TODO()
                },
            )

        }
    }
}
