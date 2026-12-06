package com.example.rentnear.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rentnear.Screens.ProfileScreen
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.rentNearNavigationBar


val PROFILE_TRANSITION_MS = 260
@Composable
fun RentNearNavHost(
) {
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
            }
        ){
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}