package com.kitchenwise.fridgebuddy.data.remote.dto

import com.kitchenwise.fridgebuddy.domain.model.Recipe

/**
 * Data transfer object representing a recipe returned by the remote API.
 *
 * This type mirrors the payload structure of the backend and is mapped
 * into the domain model before use in business logic or UI layers.
 */
data class RecipeDto(
    // Unique identifier returned by the remote recipe API.
    val id: String,

    // Recipe title field received from the API.
    val title: String,

    // Short textual description of the recipe, when provided by the backend.
    val summary: String? = null,

    // URL string pointing to an image resource representing the recipe.
    val image: String? = null,

    // Optional URL to the full recipe details at the original source.
    val sourceUrl: String? = null,

    // List of ingredient entries already matched with inventory items.
    val usedIngredients: List<IngredientEntryDto>? = null,

    // List of ingredient entries that are still missing from the inventory.
    val missedIngredients: List<IngredientEntryDto>? = null,

    // Total preparation and cooking time in minutes, if available.
    val readyInMinutes: Int? = null
)

/**
 * Minimal representation of an ingredient entry as returned by the API.
 *
 * Only the name field is required for mapping into the domain model.
 */
data class IngredientEntryDto(
    val name: String
)

/**
 * Maps a [RecipeDto] instance into the domain level [Recipe] model.
 *
 * This function normalises nullable fields and aligns terminology
 * between the remote API and the app's internal representation.
 *
 * @return [Recipe] constructed from this DTO.
 */
fun RecipeDto.toDomain(): Recipe {
    // Normalises null ingredient lists into empty collections.
    val used = usedIngredients?.map { it.name } ?: emptyList()
    val missing = missedIngredients?.map { it.name } ?: emptyList()

    // Normalises the summary into a non-null description string.
    val description = summary ?: ""

    return Recipe(
        id = id,
        title = title,
        description = description,
        imageUrl = image,
        sourceUrl = sourceUrl,
        usedIngredientNames = used,
        missingIngredientNames = missing,
        totalTimeMinutes = readyInMinutes
    )
}