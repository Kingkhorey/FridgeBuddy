package com.kitchenwise.fridgebuddy.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data holder describing one bottom navigation destination.
 *
 * This type remains independent of the navigation implementation and
 * can be created by the hosting activity or nav graph.
 *
 * @param route unique string used by the navigation system.
 * @param icon image vector displayed for the destination.
 * @param label human readable label shown under the icon.
 */
data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

/**
 * Bottom navigation bar for the main FridgeBuddy screens.
 *
 * The calling code supplies the destination items, the current route
 * and a handler for navigation events.
 *
 * @param items list of bottom navigation destinations.
 * @param currentRoute route string representing the currently selected destination.
 * @param onItemClick callback invoked when an item is selected.
 * @param modifier modifier instance applied to the navigation bar.
 */
@Composable
fun FridgeBottomBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { item ->
            val selected = item.route == currentRoute

            NavigationBarItem(
                selected = selected,
                onClick = { onItemClick(item) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                alwaysShowLabel = true
            )
        }
    }
}