package com.example.rentnear.ui.discovery.components


enum class SortType(val label: String) {
    DEFAULT("Default"),
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    PRICE_HIGH_TO_LOW("Price: High to Low"),
    DISTANCE("Nearest First"),
    RECENTLY_ADDED("Recently Added")
}