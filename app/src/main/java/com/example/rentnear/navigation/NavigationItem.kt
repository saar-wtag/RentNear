package com.example.rentnear.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Map
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.rentnear.ui.addproperty.AddScreen
import com.example.rentnear.ui.discovery.DiscoverScreen
import com.example.rentnear.ui.library.LibraryScreen
import com.example.rentnear.ui.map.MapScreen

data class NavigationItem(
    val title: String,
    val icon: ImageVector,
    val routes: NavBarRoutes,
    val screen: @Composable (onViewDetails: (String) -> Unit) -> Unit,
)

val navItems =
    listOf<NavigationItem>(
        NavigationItem(
            title = "Discover",
            icon = Icons.Default.Home,
            routes = NavBarRoutes.Discover,
            screen = { onViewDetails -> DiscoverScreen(onViewDetails = onViewDetails) },
        ),
        NavigationItem(
            title = "Map",
            icon = Icons.Default.Map,
            routes = NavBarRoutes.Map,
            screen = { onViewDetails -> MapScreen(onViewDetails = onViewDetails) },
        ),
        NavigationItem(
            title = "Add",
            icon = Icons.Default.Add,
            routes = NavBarRoutes.Add,
            screen = { _ -> AddScreen() },
        ),
        NavigationItem(
            title = "Library",
            icon = Icons.Default.LibraryBooks,
            routes = NavBarRoutes.Library,
            screen = { onViewDetails -> LibraryScreen(onViewDetails = onViewDetails) },
        ),
    )
