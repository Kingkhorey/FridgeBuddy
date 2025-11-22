package com.kitchenwise.fridgebuddy.ui.screen.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitchenwise.fridgebuddy.data.repository.FoodRepository
import com.kitchenwise.fridgebuddy.domain.model.FoodItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Default number of days used when computing expiry distance for UI hints.
private const val DEFAULT_DAYS_WINDOW: Long = 3L

/**
 * UI state container for the inventory screen.
 *
 * This state tracks loading, data, search query and error message.
 */
data class InventoryUiState(
    // Flag indicating that a load operation is ongoing.
    val isLoading: Boolean = false,
    // Current list of items shown by the UI, after filtering.
    val items: List<FoodItem> = emptyList(),
    // Search query string used for local filtering.
    val searchQuery: String = "",
    // Optional error message suitable for display.
    val errorMessage: String? = null
)

/**
 * ViewModel responsible for exposing inventory data to the UI.
 *
 * This ViewModel uses [FoodRepository] as a single source of truth for
 * local inventory and remote recipe interactions.
 *
 * @param repository repository providing access to food items.
 */
@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: FoodRepository
) : ViewModel() {

    // Backing state flow for the inventory UI.
    private val _uiState: MutableStateFlow<InventoryUiState> =
        MutableStateFlow(InventoryUiState(isLoading = true))

    // Public read-only view of the UI state.
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    // Internal cache of all items before filtering.
    private var allItems: List<FoodItem> = emptyList()

    init {
        // Starts observing inventory changes as soon as the ViewModel is created.
        observeInventory()
    }

    /**
     * Observes the repository stream of items and updates UI state.
     */
    private fun observeInventory() {
        viewModelScope.launch {
            try {
                repository
                    .getAllItemsStream()
                    .collect { items ->
                        allItems = items
                        applyFilterAndUpdate()
                    }
            } catch (e: Exception) {
                // Updates state to reflect the failure while keeping existing data.
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to load inventory."
                    )
                }
            } finally {
                // Clears the loading flag once collection is active or an error occurred.
                _uiState.update { current ->
                    current.copy(isLoading = false)
                }
            }
        }
    }

    /**
     * Handles changes to the search query from the UI.
     *
     * @param query latest query string typed in the search field.
     */
    fun onSearchQueryChange(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query
            )
        }
        applyFilterAndUpdate()
    }

    /**
     * Triggers a manual refresh of the inventory stream.
     *
     * This method resets the error message and sets the loading flag
     * before re-subscribing to the repository stream.
     */
    fun refresh() {
        _uiState.update { current ->
            current.copy(
                isLoading = true,
                errorMessage = null
            )
        }
        observeInventory()
    }

    /**
     * Requests deletion of a specific item from the repository.
     *
     * @param item domain model that should be removed.
     */
    @Suppress("unused")
    fun deleteItem(item: FoodItem) {
        viewModelScope.launch {
            try {
                repository.deleteItem(item)
            } catch (_: Exception) {
                // Error handling for deletion may be added if required by UI.
            }
        }
    }

    /**
     * Applies the current search query filter and updates the UI state.
     *
     * This function is called whenever the backing item list or query
     * string changes.
     */
    private fun applyFilterAndUpdate() {
        val currentQuery = _uiState.value.searchQuery.trim()

        // Filters items when a non-empty query is present.
        val filteredItems = if (currentQuery.isEmpty()) {
            allItems
        } else {
            val token = currentQuery.lowercase()
            allItems.filter { item ->
                item.name.lowercase().contains(token) ||
                        item.category.lowercase().contains(token) ||
                        item.location.lowercase().contains(token)
            }
        }

        _uiState.update { current ->
            current.copy(
                items = filteredItems,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    /**
     * Computes an approximate days-until-expiry value for a given item.
     *
     * This convenience method delegates to [FoodItem.daysUntilExpiry]
     * using the current system time.
     *
     * @param item food item whose expiry distance should be computed.
     * @return number of days until expiry, negative when already expired.
     */
    fun daysUntilExpiry(item: FoodItem): Long {
        val now = System.currentTimeMillis()
        return item.daysUntilExpiry(now)
    }

    /**
     * Returns a short hint describing how urgent an item is relative to expiry.
     *
     * This helper can support small badges or tooltips in the UI.
     *
     * @param item food item to evaluate.
     * @return textual label describing urgency.
     */
    @Suppress("unused")
    fun urgencyHint(item: FoodItem): String {
        val daysRemaining = daysUntilExpiry(item)
        return when {
            daysRemaining < 0L -> "Expired"
            daysRemaining == 0L -> "Use today"
            daysRemaining <= DEFAULT_DAYS_WINDOW -> "Use soon"
            else -> "Plenty of time"
        }
    }
}