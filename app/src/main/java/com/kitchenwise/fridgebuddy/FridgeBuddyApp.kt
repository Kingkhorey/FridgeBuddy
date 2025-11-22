package com.kitchenwise.fridgebuddy

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kitchenwise.fridgebuddy.navigation.Destinations
import com.kitchenwise.fridgebuddy.navigation.FridgeBuddyNavGraph
import com.kitchenwise.fridgebuddy.ui.components.BottomNavItem
import com.kitchenwise.fridgebuddy.ui.components.FridgeBottomBar
import com.kitchenwise.fridgebuddy.ui.theme.FridgeBuddyTheme
import dagger.hilt.android.HiltAndroidApp

// Application class used by Hilt to bootstrap dependency injection.
@HiltAndroidApp
class FridgeBuddyApp : Application()

/**
 * Root composable of the FridgeBuddy application.
 *
 * This composable sets up theming, navigation controller and
 * the bottom navigation bar.
 */
@Composable
fun FridgeBuddyAppRoot() {
    FridgeBuddyTheme {
        // Navigation controller shared across all screens.
        val navController = rememberNavController()

        // Tracks the current back stack entry to determine the active route.
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute: String? = navBackStackEntry?.destination?.route

        // Determines whether the bottom bar should be visible.
        val showBottomBar: Boolean = remember(currentRoute) {
            currentRoute != null && Destinations.bottomBarRoutes.contains(currentRoute)
        }

        val bottomNavItems: List<BottomNavItem> = remember {
            Destinations.bottomBarRoutes.map { route ->
                when (route) {
                    "inventory" -> BottomNavItem(
                        route = route,
                        icon = Icons.Filled.Home,
                        label = "Inventory"
                    )

                    "recipes" -> BottomNavItem(
                        route = route,
                        icon = Icons.Filled.Search,
                        label = "Recipes"
                    )

                    "stats" -> BottomNavItem(
                        route = route,
                        icon = Icons.Filled.BarChart,
                        label = "Stats"
                    )

                    "settings" -> BottomNavItem(
                        route = route,
                        icon = Icons.Filled.Settings,
                        label = "Settings"
                    )

                    else -> BottomNavItem(
                        route = route,
                        icon = Icons.Filled.Home,
                        label = route
                    )
                }
            }
        }

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    FridgeBottomBar(
                        items = bottomNavItems,
                        currentRoute = currentRoute,
                        onItemClick = { item ->
                            val targetRoute = item.route
                            if (targetRoute != currentRoute) {
                                navController.navigate(targetRoute) {
                                    // Pops up to the start destination to maintain a single stack.
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { paddingValues ->
            FridgeBuddyNavGraph(
                navController = navController,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}