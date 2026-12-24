package com.example.rentnear.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar as M3NavigationBar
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationBar(
    navController: NavController,
    activeTab: NavigationItem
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
                }
            )
        },
        bottomBar = {
            M3NavigationBar(
                windowInsets = NavigationBarDefaults.windowInsets,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                navItems.forEach { destination ->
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
                                contentDescription = destination.title
                            )
                        },
                        label = { Text(destination.title) }
                    )
                }
            }
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(contentPadding)
        ) {
            activeTab.screen()
        }
    }
}
