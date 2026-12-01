package com.example.rentnear

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rentnear.activity.ProfileActivity
import com.example.rentnear.navigation.NavigationItem
import com.example.rentnear.navigation.ProfileRoute
import com.example.rentnear.navigation.RentNearNavHost
import com.example.rentnear.navigation.navItems
import com.example.rentnear.ui.TopBarScreen


//@Preview(showBackground = true, showSystemUi = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rentNearNavigationBar(innerPadding: PaddingValues){

    val context = LocalContext.current
    val navController = rememberNavController()
    // keep track of the current Screemn
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    // find the curent destination
    val currentDestination = navBackStackEntry?.destination

    Log.d("ActiveTab", "${currentDestination?.route}")

    val isTopLevelTab = navItems.any { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.routes::class) } == true
    }
    val activeTab: NavigationItem = navItems.find { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.routes::class) } == true
    } ?: navItems.first()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
             if(isTopLevelTab){
                 TopBarScreen(
                     title = activeTab.title,
                     onProfileClick = {
                         navController.navigate(route = ProfileRoute){
                             popUpTo(navController.graph.findStartDestination().id){
                                 saveState = true
                             }
                             launchSingleTop = true
                             restoreState = true
                         }
                     }
                 )
             }

        },
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets, containerColor = MaterialTheme.colorScheme.surface) {
                navItems.forEachIndexed { index, destination ->
                    val selected = currentDestination?.hasRoute(destination.routes::class) == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(route = destination.routes){
                                popUpTo(navController.graph.findStartDestination().id){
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
        RentNearNavHost(navController, contentPadding, innerPadding)
    }

}
