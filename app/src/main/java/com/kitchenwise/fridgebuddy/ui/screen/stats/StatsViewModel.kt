package com.kitchenwise.fridgebuddy.ui.screen.stats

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

// Threshold used for counting items that are expiring soon.
private const val EXPIRING_SOON_DAYS_THRESHOLD: Long = 3L

/**
 * UI state container for the statistics screen.
 *
 * This state aggregates inventory information into simple metrics.
 */
data class StatsUiState(
    // Flag indicating that statistics are currently being calculated.
    val isLoading: Boolean = true,
    // Total number of items present in the inventory.
    val totalItems: Int = 0,
    // Number of items that are already expired.
    val expiredItems: Int = 0,
    // Number of items that will expire within the configured threshold.
    val expiringSoonItems: Int = 0,
    // Average number of days until expiry for non-expired items.
    val averageDaysUntilExpiry: Double? = null,
    // Optional error message suitable for display when loading fails.
    val errorMessage: String? = null
)

/**
 * ViewModel responsible for computing inventory statistics.
 *
 * This ViewModel observes the stream of items from [FoodRepository]
 * and derives aggregate metrics for display.
 *
 * @param repository repository exposing inventory data.
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: FoodRepository
) : ViewModel() {

    // Backing state flow for the statistics UI.
    private val _uiState: MutableStateFlow<StatsUiState> =
        MutableStateFlow(StatsUiState())

    // Public read-only view of the UI state.
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        // Starts observing item changes as soon as the ViewModel is constructed.
        observeInventoryStats()
    }

    /**
     * Observes the inventory stream and updates the statistics UI state.
     */
    private fun observeInventoryStats() {
        viewModelScope.launch {
            try {
                repository
                    .getAllItemsStream()
                    .collect { items ->
                        val now = System.currentTimeMillis()
                        val totalCount = items.size
                        val expiredCount = countExpired(items, now)
                        val expiringSoonCount = countExpiringSoon(items, now)
                        val averageDays = calculateAverageDaysUntilExpiry(items, now)

                        _uiState.update { current ->
                            current.copy(
                                isLoading = false,
                                totalItems = totalCount,
                                expiredItems = expiredCount,
                                expiringSoonItems = expiringSoonCount,
                                averageDaysUntilExpiry = averageDays,
                                errorMessage = null
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to compute statistics."
                    )
                }
            }
        }
    }

    /**
     * Counts the number of items that have already expired.
     *
     * @param items list of items to inspect.
     * @param nowMillis current time expressed as epoch milliseconds.
     * @return count of expired items.
     */
    private fun countExpired(
        items: List<FoodItem>,
        nowMillis: Long
    ): Int {
        return items.count { item -> item.isExpired(nowMillis) }
    }

    /**
     * Counts the number of items that will expire within the configured window.
     *
     * @param items list of items to inspect.
     * @param nowMillis current time expressed as epoch milliseconds.
     * @return count of items that are not yet expired and expire soon.
     */
    private fun countExpiringSoon(
        items: List<FoodItem>,
        nowMillis: Long
    ): Int {
        return items.count { item ->
            val days = item.daysUntilExpiry(nowMillis)
            days in 0..EXPIRING_SOON_DAYS_THRESHOLD
        }
    }

    /**
     * Calculates the average number of days until expiry for non-expired items.
     *
     * @param items list of items to inspect.
     * @param nowMillis current time expressed as epoch milliseconds.
     * @return average days until expiry as a [Double], or null when no days exist.
     */
    private fun calculateAverageDaysUntilExpiry(
        items: List<FoodItem>,
        nowMillis: Long
    ): Double? {
        val daysList = items
            .map { item -> item.daysUntilExpiry(nowMillis) }
            .filter { days -> days >= 0L }

        if (daysList.isEmpty()) {
            return null
        }

        // Computes the arithmetic mean as a double precision value.
        return daysList
            .map { it.toDouble() }
            .average()
    }
}