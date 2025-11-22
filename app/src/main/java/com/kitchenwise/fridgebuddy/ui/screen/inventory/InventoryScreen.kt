package com.kitchenwise.fridgebuddy.ui.screen.inventory

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kitchenwise.fridgebuddy.R
import com.kitchenwise.fridgebuddy.domain.model.FoodItem
import com.kitchenwise.fridgebuddy.ui.components.ErrorState
import com.kitchenwise.fridgebuddy.ui.components.FridgeTopBar
import com.kitchenwise.fridgebuddy.ui.components.ItemCard
import com.kitchenwise.fridgebuddy.ui.components.LoadingState

/**
 * Root composable for the inventory list screen.
 *
 * This composable obtains the [InventoryViewModel] from Hilt, observes
 * its state and renders the corresponding UI.
 *
 * @param onItemClick callback invoked when an item is tapped, passing its identifier.
 * @param onAddItemClick callback invoked when the add button is pressed.
 * @param modifier modifier instance applied to the root scaffold.
 * @param viewModel ViewModel instance for this screen, injected by default.
 */
@Composable
fun InventoryScreen(
    onItemClick: (Long) -> Unit,
    onAddItemClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InventoryViewModel = hiltViewModel()
) {
    // Collects the latest UI state from the ViewModel.
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            FridgeTopBar(
                title = "Inventory"
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddItemClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { paddingValues ->
        val errorMessage = uiState.errorMessage

        when {
            uiState.isLoading -> {
                LoadingState(
                    message = "Loading inventory…",
                    modifier = Modifier.padding(paddingValues)
                )
            }

            errorMessage != null -> {
                ErrorState(
                    message = errorMessage,
                    onRetry = { viewModel.refresh() },
                    modifier = Modifier.padding(paddingValues)
                )
            }

            else -> {
                InventoryContent(
                    items = uiState.items,
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onItemClick = onItemClick,
                    daysUntilExpiryProvider = viewModel::daysUntilExpiry,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

/**
 * Internal composable that renders the search field and the item list.
 *
 * @param items list of food items to display.
 * @param searchQuery current search query string.
 * @param onSearchQueryChange callback invoked when the query changes.
 * @param onItemClick callback invoked when an item card is tapped.
 * @param daysUntilExpiryProvider function that returns days-to-expiry for a given item.
 * @param modifier modifier instance applied to the content container.
 */
@Composable
private fun InventoryContent(
    items: List<FoodItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onItemClick: (Long) -> Unit,
    daysUntilExpiryProvider: (FoodItem) -> Long,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Top,
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_fridge_logo),
                        contentDescription = "FridgeBuddy logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Your fridge at a glance",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Search, review and update what you have.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }

                OutlinedTextField(
                    value = TextFieldValue(searchQuery),
                    onValueChange = { value -> onSearchQueryChange(value.text) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    label = {
                        Text(text = "Search items")
                    },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (items.isEmpty()) {
                    Text(
                        text = "No items found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            items(
                items = items,
                key = { item -> item.id ?: item.hashCode().toLong() }
            ) { item ->
                val daysUntilExpiry = daysUntilExpiryProvider(item)

                ItemCard(
                    item = item,
                    daysUntilExpiry = daysUntilExpiry,
                    modifier = Modifier.padding(vertical = 4.dp),
                    onClick = {
                        val id = item.id
                        if (id != null) {
                            onItemClick(id)
                        }
                    }
                )
            }
        }
    }
}