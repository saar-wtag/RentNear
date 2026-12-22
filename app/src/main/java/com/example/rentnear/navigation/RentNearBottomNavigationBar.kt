package com.example.rentnear.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.rentnear.ui.TopBarScreen
import com.example.rentnear.ui.addproperty.AddScreen
import com.example.rentnear.ui.discovery.DiscoverScreen
import com.example.rentnear.ui.library.LibraryScreen
import com.example.rentnear.ui.map.MapScreen

@Composable
fun rentNearNavigationBar(
    navController: NavController,
    activeTab: NavigationItem,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBarScreen(
                title = activeTab.title,
                onProfileClick = {
                    navController.navigate(route = ProfileRoute) {
                        launchSingleTop = true
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets, containerColor = MaterialTheme.colorScheme.background) {
                navItems.forEachIndexed { index, destination ->
                    val selected = currentDestination?.hasRoute(destination.routes::class) == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(route = destination.routes) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.title,
                            )
                        },
                        label = { Text(destination.title) },
                    )
                }
            }
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(contentPadding)
                .background(color = MaterialTheme.colorScheme.surface)
                .consumeWindowInsets(contentPadding)
            ,
        ) {
            when (activeTab.routes) {
                NavBarRoutes.Library -> {
                    LibraryScreen(
                        onCreateDraft = {
                            navController.navigate(NavBarRoutes.Add) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onContinueDraft = { navController.navigate(DraftRoute(it)) },
                        onViewDetails = { propertyId ->
                            navController.navigate(DetailsRoute(propertyId))
                        },
                        onEditClick = { propertyId ->
                            navController.navigate(EditPropertyRoute(propertyId))
                        }
                    )
                }
                NavBarRoutes.Discover -> {
                    DiscoverScreen(
                        onViewDetails = { propertyId ->
                            navController.navigate(DetailsRoute(propertyId))
                        }
                    )
                }
                NavBarRoutes.Map -> {
                    MapScreen(
                        onViewDetails = { propertyId ->
                            navController.navigate(DetailsRoute(propertyId))
                        }
                    )
                }
                NavBarRoutes.Add -> {
                    AddScreen()
                }
                else -> {
                    activeTab.screen { propertyId ->
                        navController.navigate(DetailsRoute(propertyId))
                    }
                }
            }
        }
    }
}
