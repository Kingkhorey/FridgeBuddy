package com.kitchenwise.fridgebuddy.ui.screen.recipes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kitchenwise.fridgebuddy.R
import com.kitchenwise.fridgebuddy.domain.model.Recipe
import com.kitchenwise.fridgebuddy.ui.components.ErrorState
import com.kitchenwise.fridgebuddy.ui.components.FridgeTopBar
import com.kitchenwise.fridgebuddy.ui.components.LoadingState

/**
 * Screen that displays recipes suggested from the current inventory.
 *
 * This composable observes [RecipesViewModel] and renders loading,
 * error or list content accordingly.
 *
 * @param modifier modifier instance applied to the root scaffold.
 * @param viewModel ViewModel instance supplied by Hilt.
 */
@Composable
fun RecipesScreen(
    modifier: Modifier = Modifier,
    viewModel: RecipesViewModel = hiltViewModel()
) {
    // Captures the latest UI state value from the State flow.
    val state by viewModel.uiState.collectAsState()

    // Ensures recipes are refreshed whenever this screen enters composition,
    // even if the ViewModel instance already exists in the back stack.
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            FridgeTopBar(
                title = "Recipes"
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        val errorMessage: String? = state.errorMessage

        val baseModifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(paddingValues)

        when {
            state.isLoading -> {
                LoadingState(
                    message = "Loading recipes…",
                    modifier = baseModifier
                )
            }

            errorMessage != null -> {
                ErrorState(
                    message = errorMessage,
                    onRetry = { viewModel.refresh() },
                    modifier = baseModifier
                )
            }

            state.isEmptyInventory -> {
                RecipesEmptyInventoryMessage(
                    modifier = baseModifier
                )
            }

            else -> {
                RecipesContent(
                    recipes = state.recipes,
                    modifier = baseModifier
                )
            }
        }
    }
}

/**
 * Renders a simple message prompting the user to add inventory items.
 *
 * @param modifier modifier instance applied to the container.
 */
@Composable
private fun RecipesEmptyInventoryMessage(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_fridge_logo),
            contentDescription = "FridgeBuddy logo",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "No recipes yet.",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add items to the inventory to receive suggested recipes.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

/**
 * Renders the list of recipes in a vertically scrolling column.
 *
 * @param recipes list of recipes to display.
 * @param modifier modifier instance applied to the list container.
 */
@Composable
private fun RecipesContent(
    recipes: List<Recipe>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_fridge_logo),
                contentDescription = "FridgeBuddy logo",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Smart recipe suggestions",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(
                items = recipes,
                key = { recipe -> recipe.id }
            ) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Card component that presents basic information about a single recipe.
 *
 * @param recipe domain level recipe model.
 * @param modifier modifier instance applied to the card.
 */
@Composable
private fun RecipeCard(
    recipe: Recipe,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (recipe.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recipe.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            if (recipe.usedIngredientNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Uses: ${recipe.usedIngredientNames.joinToString()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (recipe.missingIngredientNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Missing: ${recipe.missingIngredientNames.joinToString()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            if (recipe.totalTimeMinutes != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Estimated time: ${recipe.totalTimeMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}