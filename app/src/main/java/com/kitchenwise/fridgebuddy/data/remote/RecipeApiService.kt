package com.kitchenwise.fridgebuddy.data.remote

import com.kitchenwise.fridgebuddy.data.remote.dto.RecipeDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service definition for recipe related network calls.
 *
 * This interface describes how the app communicates with a remote
 * recipe provider using HTTP requests.
 */
interface RecipeApiService {

    /**
     * Requests recipes that match a comma separated list of ingredient names.
     *
     * The exact endpoint and parameter semantics are configured at the
     * Retrofit level through the base URL and any interceptors.
     *
     * @param ingredients comma separated ingredient names from the inventory.
     * @param limit maximum number of recipes to return.
     * @return list of [RecipeDto] instances provided by the backend.
     */
    @GET("recipes/findByIngredients")
    suspend fun getRecipesByIngredients(
        // Comma separated ingredient list, for example "milk,eggs,cheese".
        @Query("ingredients") ingredients: String,
        // Upper bound on the number of recipes returned by the backend.
        @Query("number") limit: Int = 20
    ): List<RecipeDto>
}