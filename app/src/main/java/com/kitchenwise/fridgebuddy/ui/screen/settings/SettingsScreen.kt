package com.kitchenwise.fridgebuddy.ui.screen.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kitchenwise.fridgebuddy.R
import com.kitchenwise.fridgebuddy.ui.components.ErrorState
import com.kitchenwise.fridgebuddy.ui.components.FridgeTopBar
import com.kitchenwise.fridgebuddy.ui.components.LoadingState
import com.kitchenwise.fridgebuddy.ui.screen.stats.StatsUiState
import com.kitchenwise.fridgebuddy.ui.screen.stats.StatsViewModel
import java.util.Locale

/**
 * Screen that presents aggregate statistics about the inventory.
 *
 * This composable observes [com.kitchenwise.fridgebuddy.ui.screen.stats.StatsViewModel] and displays summary cards,
 * loading indicators or error messages as appropriate.
 *
 * @param modifier modifier instance applied to the root scaffold.
 * @param viewModel ViewModel instance supplied by Hilt.
 */
@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            FridgeTopBar(
                title = "Stats"
            )
        }
    ) { paddingValues ->
        val errorMessage = state.errorMessage

        val baseModifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.06f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(paddingValues)

        when {
            state.isLoading -> {
                LoadingState(
                    message = "Calculating statistics…",
                    modifier = baseModifier
                )
            }

            errorMessage != null -> {
                ErrorState(
                    message = errorMessage,
                    modifier = baseModifier
                )
            }

            else -> {
                StatsContent(
                    state = state,
                    modifier = baseModifier
                )
            }
        }
    }
}

/**
 * Internal composable that renders the statistics cards.
 *
 * @param state current [com.kitchenwise.fridgebuddy.ui.screen.stats.StatsUiState] produced by the ViewModel.
 * @param modifier modifier instance applied to the content container.
 */
@Composable
private fun StatsContent(
    state: StatsUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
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
                    text = "Inventory overview",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Quick insight into what is in your fridge.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        StatsCard(
            title = "Total items",
            value = state.totalItems.toString(),
            description = "Number of items currently stored in the inventory."
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatsCard(
            title = "Expired items",
            value = state.expiredItems.toString(),
            description = "Items that have passed their expiry date."
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatsCard(
            title = "Expiring soon",
            value = state.expiringSoonItems.toString(),
            description = "Items that should be used within the next few days."
        )

        Spacer(modifier = Modifier.height(12.dp))

        val averageLabel = state.averageDaysUntilExpiry?.let { days ->
            // Rounds the average to one decimal place for display.
            String.format(Locale.getDefault(), "%.1f days", days)
        } ?: "No non-expired items"

        StatsCard(
            title = "Average days remaining",
            value = averageLabel,
            description = "Average remaining lifetime for items that are still valid."
        )
    }
}

/**
 * Card element used to present a single statistic.
 *
 * @param title title text describing the metric.
 * @param value primary value to display.
 * @param description supporting explanation for the metric.
 * @param modifier modifier instance applied to the card.
 */
@Composable
private fun StatsCard(
    title: String,
    value: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}