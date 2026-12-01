package com.example.rentnear.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.rentnear.Screens.ProfileScreen

@Composable
fun RentNearNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavBarRoutes.Discover,
        modifier = modifier.padding(innerPadding)
    ) {
        navItems.forEach { item ->
            when (item.routes) {
                NavBarRoutes.Discover -> composable<NavBarRoutes.Discover> { item.screen() }
                NavBarRoutes.Map -> composable<NavBarRoutes.Map> { item.screen() }
                NavBarRoutes.Add -> composable<NavBarRoutes.Add> { item.screen() }
                NavBarRoutes.Library -> composable<NavBarRoutes.Library> { item.screen() }
            }
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}