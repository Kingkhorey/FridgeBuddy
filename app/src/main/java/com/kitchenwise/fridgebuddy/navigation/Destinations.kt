package com.kitchenwise.fridgebuddy.navigation

// Centralised route definitions used across the navigation graph.
object Destinations {

    // Route used for the inventory listing screen.
    const val INVENTORY_ROUTE: String = "inventory"

    // Route used for the recipes screen.
    const val RECIPES_ROUTE: String = "recipes"

    // Route used for the statistics screen.
    const val STATS_ROUTE: String = "stats"

    // Route used for the settings screen.
    const val SETTINGS_ROUTE: String = "settings"

    // Base route used for the item detail screen.
    const val ITEM_DETAIL_ROUTE: String = "item_detail"

    // Navigation argument key for the item identifier.
    const val ARG_ITEM_ID: String = "itemId"

    // Routes that should display the persistent bottom navigation bar.
    val bottomBarRoutes: List<String> = listOf(
        INVENTORY_ROUTE,
        RECIPES_ROUTE,
        STATS_ROUTE,
        SETTINGS_ROUTE
    )
}