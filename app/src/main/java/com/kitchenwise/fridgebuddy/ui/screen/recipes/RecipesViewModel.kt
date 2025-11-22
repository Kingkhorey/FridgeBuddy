package com.kitchenwise.fridgebuddy.ui.screen.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitchenwise.fridgebuddy.data.repository.FoodRepository
import com.kitchenwise.fridgebuddy.domain.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state container for the recipes screen.
 *
 * This state tracks loading status, recipe lists, error messages
 * and whether the inventory is empty.
 */
data class RecipesUiState(
    // Flag indicating that recipes are currently loading.
    val isLoading: Boolean = false,
    // List of recipes to display in the UI.
    val recipes: List<Recipe> = emptyList(),
    // Optional error message that can be displayed on the screen.
    val errorMessage: String? = null,
    // Flag indicating that no items are present in the inventory.
    val isEmptyInventory: Boolean = false
)

/**
 * ViewModel responsible for retrieving recipes based on the inventory.
 *
 * This ViewModel uses [FoodRepository] to obtain a snapshot of the
 * current inventory and to request matching recipes from the remote API.
 *
 * @param repository repository that exposes inventory and recipe data.
 */
@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val repository: FoodRepository
) : ViewModel() {

    // Backing state flow for the recipes UI.
    private val _uiState: MutableStateFlow<RecipesUiState> =
        MutableStateFlow(RecipesUiState(isLoading = true))

    // Public read-only state flow exposed to UI consumers.
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    init {
        // Loads recipes as soon as the ViewModel is created.
        loadRecipes()
    }

    /**
     * Initiates a refresh of recipes based on the current inventory.
     */
    fun refresh() {
        loadRecipes()
    }

    /**
     * Performs the main recipe loading operation.
     *
     * This method reads a snapshot of the inventory from [FoodRepository],
     * then requests matching recipes from the remote service.
     */
    private fun loadRecipes() {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val items = repository.getAllItemsStream().first()

                if (items.isEmpty()) {
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            recipes = emptyList(),
                            isEmptyInventory = true,
                            errorMessage = null
                        )
                    }
                    return@launch
                }

                val recipes = repository.getRecipesForInventory(items)

                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        recipes = recipes,
                        isEmptyInventory = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to load recipes."
                    )
                }
            }
        }
    }
}