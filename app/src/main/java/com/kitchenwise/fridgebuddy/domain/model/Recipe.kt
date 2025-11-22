package com.kitchenwise.fridgebuddy.domain.model

/**
 * Represents a recipe suggested based on the current inventory.
 *
 * This model stays independent of any specific remote API shape
 * so that different providers can be mapped into a single form.
 */
data class Recipe(
    // Stable identifier for the recipe, originating from an API or local cache.
    val id: String,

    // Human readable recipe title, for example "Creamy Tomato Pasta".
    val title: String,

    // Short description or summary of the recipe for quick reading on list cards.
    val description: String,

    // Optional URL to a preview image. A null value indicates no image is available.
    val imageUrl: String? = null,

    // Optional URL for full recipe instructions in a browser or WebView.
    val sourceUrl: String? = null,

    // Names of ingredients present in the household inventory and required by this recipe.
    val usedIngredientNames: List<String> = emptyList(),

    // Names of required ingredients that are not currently available in the inventory.
    val missingIngredientNames: List<String> = emptyList(),

    // Approximate total preparation and cooking time in minutes, if known.
    val totalTimeMinutes: Int? = null
) {

    /**
     * Checks whether this recipe matches a simple textual search.
     *
     * The check is performed against the title, description and ingredient names
     * using a case-insensitive substring operation.
     *
     * @param query free text query string.
     * @return true if any relevant field contains the query substring.
     */
    @Suppress("unused")
    fun matchesSearchQuery(query: String): Boolean {
        // Normalises the query to lower case and removes surrounding whitespace.
        val token = query.trim().lowercase()
        if (token.isEmpty()) {
            return true
        }

        // Builds a combined searchable text from relevant fields.
        val haystack = buildString {
            append(title.lowercase())
            append(' ')
            append(description.lowercase())
            if (usedIngredientNames.isNotEmpty()) {
                append(' ')
                append(usedIngredientNames.joinToString(" ") { it.lowercase() })
            }
            if (missingIngredientNames.isNotEmpty()) {
                append(' ')
                append(missingIngredientNames.joinToString(" ") { it.lowercase() })
            }
        }

        return haystack.contains(token)
    }
}