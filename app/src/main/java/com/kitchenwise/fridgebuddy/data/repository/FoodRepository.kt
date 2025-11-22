package com.kitchenwise.fridgebuddy.data.repository

import com.kitchenwise.fridgebuddy.data.local.dao.FoodItemDao
import com.kitchenwise.fridgebuddy.data.local.entity.FoodItemEntity
import com.kitchenwise.fridgebuddy.data.local.entity.toDomain
import com.kitchenwise.fridgebuddy.data.local.entity.toEntity
import com.kitchenwise.fridgebuddy.data.remote.RecipeApiService
import com.kitchenwise.fridgebuddy.data.remote.dto.toDomain
import com.kitchenwise.fridgebuddy.domain.model.FoodItem
import com.kitchenwise.fridgebuddy.domain.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Repository responsible for coordinating access to food items and recipes.
 *
 * This class mediates between the local Room database, the remote recipe API
 * and the domain layer models.
 */
class FoodRepository(
    // Data access object for local food item persistence.
    private val foodItemDao: FoodItemDao,
    // Retrofit powered service for remote recipe retrieval.
    private val recipeApiService: RecipeApiService
) {

    // Internal reactive stream of all food items ordered by expiry date.
    private val allItemsInternalStream: Flow<List<FoodItem>> =
        foodItemDao.getAllItemsStream().map { entities ->
            entities.map(FoodItemEntity::toDomain)
        }

    // Reactive stream of the current item count in the inventory.
    val itemCountStream: Flow<Int> = foodItemDao.observeItemCount()

    /**
     * Returns a reactive stream of all items mapped to domain models.
     *
     * @return [Flow] that emits lists of [FoodItem] instances.
     */
    fun getAllItemsStream(): Flow<List<FoodItem>> = allItemsInternalStream

    /**
     * Returns a reactive stream of the total number of items.
     *
     * @return [Flow] that emits integer counts of stored items.
     */
    @Suppress("unused")
    fun observeItemCount(): Flow<Int> = itemCountStream

    /**
     * Returns a stream of items expiring between two timestamps.
     *
     * @param fromTimestamp lower bound in Unix epoch milliseconds.
     * @param toTimestamp upper bound in Unix epoch milliseconds.
     * @return [Flow] that emits lists of [FoodItem] in the requested window.
     */
    @Suppress("unused")
    fun getItemsExpiringBetweenStream(
        fromTimestamp: Long,
        toTimestamp: Long
    ): Flow<List<FoodItem>> {
        return foodItemDao
            .getItemsExpiringBetween(fromTimestamp, toTimestamp)
            .map { entities -> entities.map(FoodItemEntity::toDomain) }
    }

    /**
     * Returns a stream of items that are already expired.
     *
     * @param currentTimeMillis current moment in Unix epoch milliseconds.
     * @return [Flow] that emits lists of expired [FoodItem] instances.
     */
    @Suppress("unused")
    fun getExpiredItemsStream(
        currentTimeMillis: Long
    ): Flow<List<FoodItem>> {
        return foodItemDao
            .getExpiredItems(currentTimeMillis)
            .map { entities -> entities.map(FoodItemEntity::toDomain) }
    }

    /**
     * Retrieves a single item by identifier from the local database.
     *
     * @param id primary key value to look up.
     * @return matching [FoodItem] or null when no row exists.
     */
    suspend fun getItemById(id: Long): FoodItem? {
        // Delegates lookup to the DAO and maps the entity to the domain model.
        val entity = foodItemDao.getItemById(id)
        return entity?.toDomain()
    }

    /**
     * Inserts or updates a food item in the local database.
     *
     * @param item domain model instance to persist.
     * @return row identifier assigned by the database.
     */
    suspend fun upsertItem(item: FoodItem): Long {
        // Converts the domain model into an entity and passes it to the DAO.
        return foodItemDao.upsertItem(item.toEntity())
    }

    /**
     * Deletes a food item based on its domain representation.
     *
     * If the identifier is null, no operation is executed.
     *
     * @param item domain model instance to remove.
     */
    suspend fun deleteItem(item: FoodItem) {
        // Uses the identifier to perform a direct delete if available.
        val id = item.id
        if (id != null) {
            foodItemDao.deleteItemById(id)
        }
    }

    /**
     * Deletes a food item directly by its identifier.
     *
     * @param id primary key of the row to delete.
     */
    suspend fun deleteItemById(id: Long) {
        foodItemDao.deleteItemById(id)
    }

    /**
     * Retrieves a snapshot of items expiring between two timestamps.
     *
     * This call collects the first emission from the corresponding stream,
     * which is suitable for background work.
     *
     * @param fromTimestamp lower bound in Unix epoch milliseconds.
     * @param toTimestamp upper bound in Unix epoch milliseconds.
     * @return list of [FoodItem] instances in the requested window.
     */
    suspend fun getItemsExpiringBetweenSnapshot(
        fromTimestamp: Long,
        toTimestamp: Long
    ): List<FoodItem> {
        // Collects the first available list from the DAO's flow.
        val entities = foodItemDao
            .getItemsExpiringBetween(fromTimestamp, toTimestamp)
            .first()
        return entities.map(FoodItemEntity::toDomain)
    }

    /**
     * Retrieves a snapshot of all items that are already expired.
     *
     * @param currentTimeMillis current moment in Unix epoch milliseconds.
     * @return list of expired [FoodItem] instances.
     */
    @Suppress("unused")
    suspend fun getExpiredItemsSnapshot(
        currentTimeMillis: Long
    ): List<FoodItem> {
        val entities = foodItemDao
            .getExpiredItems(currentTimeMillis)
            .first()
        return entities.map(FoodItemEntity::toDomain)
    }

    /**
     * Requests recipes that match the current inventory state.
     *
     * The method derives a comma separated ingredient list from the
     * provided items and passes it to the Remote API.
     *
     * @param items domain level list of [FoodItem] to build the query from.
     * @param limit maximum number of recipes to request.
     * @return list of domain [Recipe] instances mapped from remote DTOs.
     */
    suspend fun getRecipesForInventory(
        items: List<FoodItem>,
        limit: Int = 20
    ): List<Recipe> {
        // Returns an empty list when no ingredients are available.
        if (items.isEmpty()) {
            return emptyList()
        }

        // Builds a comma separated list of ingredient names for the API query.
        val ingredients = items.joinToString(separator = ",") { foodItem ->
            foodItem.name
        }

        // Calls the remote service and converts DTOs to domain models.
        val dtos = recipeApiService.getRecipesByIngredients(
            ingredients = ingredients,
            limit = limit
        )
        return dtos.map { dto -> dto.toDomain() }
    }
}