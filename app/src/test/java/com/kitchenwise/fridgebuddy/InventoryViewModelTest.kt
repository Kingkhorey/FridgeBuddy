package com.kitchenwise.fridgebuddy

import com.kitchenwise.fridgebuddy.data.local.dao.FoodItemDao
import com.kitchenwise.fridgebuddy.data.local.entity.FoodItemEntity
import com.kitchenwise.fridgebuddy.data.remote.RecipeApiService
import com.kitchenwise.fridgebuddy.data.remote.dto.RecipeDto
import com.kitchenwise.fridgebuddy.data.repository.FoodRepository
import com.kitchenwise.fridgebuddy.domain.model.FoodItem
import com.kitchenwise.fridgebuddy.ui.screen.inventory.InventoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [InventoryViewModel] using a repository backed by fakes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModelTest {

    // Fake DAO used by the repository.
    private lateinit var fakeDao: FakeFoodItemDao

    // Stub API service used by the repository.
    private lateinit var fakeApi: StubRecipeApiService

    // Repository instance used by the ViewModel.
    private lateinit var repository: FoodRepository

    // Test dispatcher used to replace Dispatchers.Main during unit tests.
    private val testDispatcher = UnconfinedTestDispatcher()

    /**
     * Initialises fake dependencies before each test.
     */
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        fakeDao = FakeFoodItemDao()
        fakeApi = StubRecipeApiService()
        repository = FoodRepository(
            foodItemDao = fakeDao,
            recipeApiService = fakeApi
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Verifies that the ViewModel exposes items emitted by the repository.
     */
    @Test
    fun uiState_reflectsItemsFromRepository() = runBlocking {
        val now = System.currentTimeMillis()

        val first = FoodItem(
            id = null,
            name = "Milk",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 1_000L,
            createdAt = now,
            updatedAt = now
        )

        val second = FoodItem(
            id = null,
            name = "Carrots",
            quantity = 4,
            category = "Produce",
            location = "Fridge",
            expiryTimestamp = now + 2_000L,
            createdAt = now,
            updatedAt = now
        )

        repository.upsertItem(first)
        repository.upsertItem(second)

        val viewModel = InventoryViewModel(repository)

        val state = viewModel.uiState.first()

        assertFalse(state.isLoading)
        assertEquals(2, state.items.size)
    }

    /**
     * Verifies that the UI state contains an empty list when no items exist.
     */
    @Test
    fun uiState_containsEmptyListWhenNoItems() = runBlocking {
        val viewModel = InventoryViewModel(repository)

        val state = viewModel.uiState.first()

        assertTrue(state.items.isEmpty())
        assertFalse(state.isLoading)
    }

    /**
     * Fake implementation of [FoodItemDao] for ViewModel testing.
     */
    private class FakeFoodItemDao : FoodItemDao {

        // In-memory list used to hold entities.
        private val items: MutableList<FoodItemEntity> = mutableListOf()

        // Reactive flow that mirrors the current list.
        private val itemsFlow: MutableStateFlow<List<FoodItemEntity>> =
            MutableStateFlow(emptyList())

        override fun getAllItemsStream(): Flow<List<FoodItemEntity>> = itemsFlow

        override suspend fun getItemById(id: Long): FoodItemEntity? {
            return items.firstOrNull { it.id == id }
        }

        override suspend fun upsertItem(item: FoodItemEntity): Long {
            val existingIndex = items.indexOfFirst { it.id == item.id && it.id != 0L }

            return if (existingIndex >= 0) {
                items[existingIndex] = item
                itemsFlow.value = items.sortedBy { it.expiryTimestamp }
                item.id
            } else {
                val nextId = if (items.isEmpty()) 1L else items.maxOf { it.id } + 1L
                val newItem = if (item.id == 0L) item.copy(id = nextId) else item
                items.add(newItem)
                itemsFlow.value = items.sortedBy { it.expiryTimestamp }
                newItem.id
            }
        }

        override suspend fun deleteItem(item: FoodItemEntity) {
            items.removeAll { it.id == item.id }
            itemsFlow.value = items.sortedBy { it.expiryTimestamp }
        }

        override suspend fun deleteItemById(id: Long) {
            items.removeAll { it.id == id }
            itemsFlow.value = items.sortedBy { it.expiryTimestamp }
        }

        override fun getItemsExpiringBetween(
            fromTimestamp: Long,
            toTimestamp: Long
        ): Flow<List<FoodItemEntity>> {
            return itemsFlow.map { list ->
                list.filter { entity ->
                    entity.expiryTimestamp in fromTimestamp..toTimestamp
                }
            }
        }

        override fun getExpiredItems(
            currentTimeMillis: Long
        ): Flow<List<FoodItemEntity>> {
            return itemsFlow.map { list ->
                list.filter { entity ->
                    entity.expiryTimestamp < currentTimeMillis
                }
            }
        }

        override fun observeItemCount(): Flow<Int> {
            return itemsFlow.map { list -> list.size }
        }
    }

    /**
     * Stub implementation of [RecipeApiService] for ViewModel testing.
     */
    private class StubRecipeApiService : RecipeApiService {

        /**
         * Returns an empty list of recipes for all requests.
         */
        override suspend fun getRecipesByIngredients(
            ingredients: String,
            limit: Int
        ): List<RecipeDto> {
            return emptyList()
        }
    }
}