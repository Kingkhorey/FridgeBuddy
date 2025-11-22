package com.kitchenwise.fridgebuddy.domain.model

/**
 * Represents a single food item in the domain layer.
 *
 * This model is consumed by ViewModels and UI code to reason about
 * inventory state without exposing Room-specific details.
 */
data class FoodItem(
    // Unique identifier of the item in the local database.
    // A null value indicates that the item has not yet been persisted.
    val id: Long? = null,

    // Human readable name of the food item, for example "Milk" or "Tomatoes".
    val name: String,

    // Quantity of the item currently available, expressed in whole units.
    val quantity: Int,

    // High level category used for filtering and statistics, for example "Dairy" or "Produce".
    val category: String,

    // Storage location string, such as "Fridge", "Freezer" or "Pantry".
    val location: String,

    // Expiry moment stored as Unix epoch time in milliseconds.
    // This timestamp is shared across layers for reminders and sorting.
    val expiryTimestamp: Long,

    // Creation timestamp in Unix epoch milliseconds, generated when the item is first saved.
    val createdAt: Long,

    // Last update timestamp in Unix epoch milliseconds, refreshed whenever the item is modified.
    val updatedAt: Long
) {

    /**
     * Determines whether this item is already expired for a given point in time.
     *
     * @param currentTimeMillis current time expressed as Unix epoch milliseconds.
     * @return true if the expiry moment is strictly earlier than the provided time.
     */
    fun isExpired(currentTimeMillis: Long): Boolean {
        // Compares the expiry timestamp against the provided clock value.
        return expiryTimestamp < currentTimeMillis
    }

    /**
     * Calculates the number of whole days until expiry from a given reference time.
     *
     * A negative result indicates that the item expired in the past.
     *
     * @param currentTimeMillis current time expressed as Unix epoch milliseconds.
     * @param millisPerDay number of milliseconds in one day, kept as a parameter for testability.
     * @return integer count of days until expiry.
     */
    fun daysUntilExpiry(
        currentTimeMillis: Long,
        millisPerDay: Long = 86_400_000L
    ): Long {
        // Computes the difference in milliseconds, then normalises to day units.
        val diff = expiryTimestamp - currentTimeMillis
        return diff / millisPerDay
    }
}