package com.kitchenwise.fridgebuddy.ui.screen.itemdetail

import androidx.lifecycle.SavedStateHandle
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Number of days added when an empty expiry is saved.
private const val DEFAULT_EXPIRY_OFFSET_DAYS: Long = 7L

// Milliseconds in a single calendar day.
private const val MILLIS_PER_DAY: Long = 86_400_000L

/**
 * UI state container for the item detail screen.
 *
 * This state tracks form fields, loading indicators, error messages
 * and completion flags.
 */
data class ItemDetailUiState(
    // Flag indicating that the screen is currently loading item data.
    val isLoading: Boolean = false,
    // Flag indicating that the form is creating a new item.
    val isNewItem: Boolean = true,
    // Text field representing the item name.
    val name: String = "",
    // Text field representing the quantity as a string.
    val quantity: String = "",
    // Text field representing the category of the item.
    val category: String = "",
    // Text field representing the storage location.
    val location: String = "",
    // Text field representing the expiry date in ISO format (YYYY-MM-DD).
    val expiryDateText: String = "",
    // Optional error message displayed by the UI.
    val errorMessage: String? = null,
    // Flag indicating that the item has been saved successfully.
    val isSaved: Boolean = false,
    // Flag indicating that the item has been deleted successfully.
    val isDeleted: Boolean = false
)

/**
 * ViewModel responsible for managing the item detail form.
 *
 * This ViewModel loads an existing [FoodItem] when an identifier is provided,
 * exposes editable fields and persists the result through [FoodRepository].
 *
 * @param repository repository that persists and retrieves food items.
 * @param savedStateHandle saved state used to obtain navigation arguments.
 */
@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    private val repository: FoodRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Navigation argument that may contain the identifier of an existing item.
    private val itemId: Long? = savedStateHandle.get<Long>("itemId")

    // Backing state flow for the item detail UI.
    private val _uiState: MutableStateFlow<ItemDetailUiState> =
        MutableStateFlow(ItemDetailUiState(isLoading = itemId != null))

    // Public read-only state flow exposed to the UI.
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

    // Holds the currently loaded item when editing an existing record.
    private var loadedItem: FoodItem? = null

    init {
        if (itemId != null) {
            loadItem(itemId)
        } else {
            // Initial state for creating a new item.
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    isNewItem = true
                )
            }
        }
    }

    /**
     * Loads the item with the given identifier and populates the UI state.
     *
     * @param id primary key of the item to load.
     */
    private fun loadItem(id: Long) {
        viewModelScope.launch {
            try {
                val item = repository.getItemById(id)
                loadedItem = item

                if (item != null) {
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val dateText = dateFormat.format(Date(item.expiryTimestamp))

                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            isNewItem = false,
                            name = item.name,
                            quantity = item.quantity.toString(),
                            category = item.category,
                            location = item.location,
                            expiryDateText = dateText,
                            errorMessage = null
                        )
                    }
                } else {
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            isNewItem = false,
                            errorMessage = "Item not found."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unable to load item."
                    )
                }
            }
        }
    }

    /**
     * Updates the name field in the UI state.
     *
     * @param value latest text entered into the name field.
     */
    fun onNameChange(value: String) {
        _uiState.update { current ->
            current.copy(name = value, errorMessage = null)
        }
    }

    /**
     * Updates the quantity field in the UI state.
     *
     * @param value latest text entered into the quantity field.
     */
    fun onQuantityChange(value: String) {
        _uiState.update { current ->
            current.copy(quantity = value, errorMessage = null)
        }
    }

    /**
     * Updates the category field in the UI state.
     *
     * @param value latest text entered into the category field.
     */
    fun onCategoryChange(value: String) {
        _uiState.update { current ->
            current.copy(category = value, errorMessage = null)
        }
    }

    /**
     * Updates the location field in the UI state.
     *
     * @param value latest text entered into the location field.
     */
    fun onLocationChange(value: String) {
        _uiState.update { current ->
            current.copy(location = value, errorMessage = null)
        }
    }

    /**
     * Updates the expiry date text field in the UI state.
     *
     * @param value latest text entered into the expiry date field.
     */
    fun onExpiryDateChange(value: String) {
        _uiState.update { current ->
            current.copy(expiryDateText = value, errorMessage = null)
        }
    }

    /**
     * Attempts to validate and persist the current form values.
     *
     * On success, [ItemDetailUiState.isSaved] is set to true.
     */
    fun saveItem() {
        val state = _uiState.value

        // Simple validation for required fields.
        if (state.name.isBlank()) {
            setErrorMessage("Name must not be empty.")
            return
        }

        val quantityInt = state.quantity.toIntOrNull()
        if (quantityInt == null || quantityInt < 0) {
            setErrorMessage("Quantity must be a non-negative number.")
            return
        }

        val expiryMillis = parseExpiryDateToMillis(
            state.expiryDateText,
            DEFAULT_EXPIRY_OFFSET_DAYS
        )

        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val existing = loadedItem

                // Preserves the original creation timestamp when editing.
                val createdAt = existing?.createdAt ?: now

                val item = FoodItem(
                    id = existing?.id,
                    name = state.name.trim(),
                    quantity = quantityInt,
                    category = state.category.trim(),
                    location = state.location.trim(),
                    expiryTimestamp = expiryMillis,
                    createdAt = createdAt,
                    updatedAt = now
                )

                repository.upsertItem(item)

                _uiState.update { current ->
                    current.copy(
                        isSaved = true,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                setErrorMessage(e.message ?: "Unable to save item.")
            }
        }
    }

    /**
     * Requests deletion of the current item if an identifier is available.
     *
     * On success, [ItemDetailUiState.isDeleted] is set to true.
     */
    fun deleteItem() {
        val id = loadedItem?.id ?: itemId ?: return

        viewModelScope.launch {
            try {
                repository.deleteItemById(id)
                _uiState.update { current ->
                    current.copy(
                        isDeleted = true,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                setErrorMessage(e.message ?: "Unable to delete item.")
            }
        }
    }

    /**
     * Helper method that sets the error message in the UI state.
     *
     * @param message text describing the error condition.
     */
    private fun setErrorMessage(message: String) {
        _uiState.update { current ->
            current.copy(errorMessage = message)
        }
    }

    /**
     * Parses an ISO date string into epoch milliseconds.
     *
     * When the string is blank or parsing fails, the result falls back
     * to the current time plus a default day offset.
     *
     * @param dateText ISO formatted date string (YYYY-MM-DD).
     * @param defaultOffsetDays number of days added when parsing fails.
     * @return epoch milliseconds corresponding to the interpreted date.
     */
    @Suppress("SameParameterValue")
    private fun parseExpiryDateToMillis(
        dateText: String,
        defaultOffsetDays: Long
    ): Long {
        val now = System.currentTimeMillis()
        if (dateText.isBlank()) {
            return now + defaultOffsetDays * MILLIS_PER_DAY
        }

        return try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val parsedDate = dateFormat.parse(dateText.trim())
            parsedDate?.time ?: (now + defaultOffsetDays * MILLIS_PER_DAY)
        } catch (_: Exception) {
            now + defaultOffsetDays * MILLIS_PER_DAY
        }
    }
}