package com.kitchenwise.fridgebuddy.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kitchenwise.fridgebuddy.ui.screen.inventory.InventoryScreen
import com.kitchenwise.fridgebuddy.ui.screen.itemdetail.ItemDetailScreen
import com.kitchenwise.fridgebuddy.ui.screen.recipes.RecipesScreen
import com.kitchenwise.fridgebuddy.ui.screen.stats.SettingsScreen
import com.kitchenwise.fridgebuddy.ui.screen.settings.StatsScreen

/**
 * Top-level navigation graph for the FridgeBuddy application.
 *
 * This composable connects all primary screens and defines how
 * identifiers and arguments are passed between them.
 *
 * @param navController controller used to drive navigation actions.
 * @param modifier modifier instance applied to the NavHost container.
 */
@Composable
fun FridgeBuddyNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.INVENTORY_ROUTE,
        modifier = modifier
    ) {
        // Inventory list screen, used as the home destination.
        composable(route = Destinations.INVENTORY_ROUTE) {
            InventoryScreen(
                onItemClick = { id ->
                    navController.navigate("${Destinations.ITEM_DETAIL_ROUTE}/$id")
                },
                onAddItemClick = {
                    navController.navigate(Destinations.ITEM_DETAIL_ROUTE)
                }
            )
        }

        // Item detail screen for creating a new item.
        composable(route = Destinations.ITEM_DETAIL_ROUTE) {
            ItemDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Item detail screen for editing an existing item.
        composable(
            route = "${Destinations.ITEM_DETAIL_ROUTE}/{${Destinations.ARG_ITEM_ID}}",
            arguments = listOf(
                navArgument(Destinations.ARG_ITEM_ID) {
                    type = NavType.LongType
                }
            )
        ) {
            ItemDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Recipes screen that displays suggestions based on inventory.
        composable(route = Destinations.RECIPES_ROUTE) {
            RecipesScreen()
        }

        // Statistics screen summarising inventory metrics.
        composable(route = Destinations.STATS_ROUTE) {
            StatsScreen()
        }

        // Settings screen exposing basic preferences.
        composable(route = Destinations.SETTINGS_ROUTE) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}