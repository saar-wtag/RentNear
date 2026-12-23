package com.example.rentnear.navigation

import android.content.Intent
import com.example.rentnear.ui.discovery.components.PropertyDetailsScreen
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.rentnear.ui.addproperty.AddScreen
import com.example.rentnear.ui.addproperty.EditPropertyScreen
import com.example.rentnear.ui.profile.ProfileScreen

val PROFILE_TRANSITION_MS = 260

@Composable
fun RentNearNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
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
                onMapClick = { d, d1, property ->
                    val uri = android.net.Uri.parse("geo:$d,$d1?q=$d,$d1(${android.net.Uri.encode(property.address)})")
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))

                },
            )

        }
        composable<DraftRoute> {
            EditPropertyScreen(
                title = "Continue Editing",
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable<EditPropertyRoute> {
            EditPropertyScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaved = {
                    navController.popBackStack()
                },
            )

        }
    }
}
