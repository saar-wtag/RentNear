package com.example.rentnear.ui.discovery.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.ui.graphics.vector.ImageVector


enum class SortType(val label: String,val icon: ImageVector) {
    DEFAULT("Default", Icons.AutoMirrored.Filled.Sort),
    PRICE_LOW_TO_HIGH("Price: Low to High", Icons.AutoMirrored.Filled.TrendingDown),
    PRICE_HIGH_TO_LOW("Price: High to Low", Icons.AutoMirrored.Filled.TrendingUp),
    DISTANCE("Nearest First", Icons.Default.NearMe),
    RECENTLY_ADDED("Recently Added", Icons.Default.Schedule);
}