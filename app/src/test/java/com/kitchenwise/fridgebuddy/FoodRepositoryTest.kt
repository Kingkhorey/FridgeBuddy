package com.kitchenwise.fridgebuddy

import com.kitchenwise.fridgebuddy.data.local.dao.FoodItemDao
import com.kitchenwise.fridgebuddy.data.local.entity.FoodItemEntity
import com.kitchenwise.fridgebuddy.data.remote.RecipeApiService
import com.kitchenwise.fridgebuddy.data.remote.dto.RecipeDto
import com.kitchenwise.fridgebuddy.data.repository.FoodRepository
import com.kitchenwise.fridgebuddy.domain.model.FoodItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [FoodRepository] using in-memory fakes.
 */
class FoodRepositoryTest {

    // Fake DAO used to simulate Room behaviour.
    private lateinit var fakeDao: FakeFoodItemDao

    // Stubbed API service that returns empty recipe lists.
    private lateinit var fakeApi: StubRecipeApiService

    // Repository instance under test.
    private lateinit var repository: FoodRepository

    /**
     * Initialises fake dependencies before each test.
     */
    @Before
    fun setUp() {
        fakeDao = FakeFoodItemDao()
        fakeApi = StubRecipeApiService()
        repository = FoodRepository(
            foodItemDao = fakeDao,
            recipeApiService = fakeApi
        )
    }

    /**
     * Verifies that upsert and stream mapping produce domain models.
     */
    @Test
    fun upsertItem_andGetAllItemsStream_returnsDomainItems() = runBlocking {
        val now = System.currentTimeMillis()

        val item = FoodItem(
            id = null,
            name = "Milk",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 1_000L,
            createdAt = now,
            updatedAt = now
        )

        repository.upsertItem(item)

        val items = repository.getAllItemsStream().first()

        assertEquals(1, items.size)
        val stored = items.first()
        assertEquals("Milk", stored.name)
        assertEquals("Dairy", stored.category)
        assertEquals("Fridge", stored.location)
    }

    /**
     * Verifies that the repository returns a single item by identifier.
     */
    @Test
    fun getItemById_returnsMatchingDomainItem() = runBlocking {
        val now = System.currentTimeMillis()

        val entity = FoodItemEntity(
            id = 5L,
            name = "Tomatoes",
            quantity = 3,
            category = "Produce",
            location = "Fridge",
            expiryTimestamp = now + 5_000L,
            createdAt = now,
            updatedAt = now
        )

        fakeDao.upsertItem(entity)

        val loaded = repository.getItemById(5L)

        assertNotNull(loaded)
        assertEquals("Tomatoes", loaded!!.name)
        assertEquals(3, loaded.quantity)
    }

    /**
     * Verifies that deletion by identifier is delegated to the DAO.
     */
    @Test
    fun deleteItemById_removesItemFromRepositoryStream() = runBlocking {
        val now = System.currentTimeMillis()

        val first = FoodItem(
            id = 1L,
            name = "Cheese",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 10_000L,
            createdAt = now,
            updatedAt = now
        )

        val second = FoodItem(
            id = 2L,
            name = "Butter",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 20_000L,
            createdAt = now,
            updatedAt = now
        )

        repository.upsertItem(first)
        repository.upsertItem(second)

        val before = repository.getAllItemsStream().first()
        assertEquals(2, before.size)

        repository.deleteItemById(1L)

        val after = repository.getAllItemsStream().first()
        assertEquals(1, after.size)
        assertEquals("Butter", after.first().name)
    }

    /**
     * Verifies that the repository composes expired items correctly.
     */
    @Test
    fun getExpiredItems_returnsDomainExpiredItems() = runBlocking {
        val now = System.currentTimeMillis()

        val expiredEntity = FoodItemEntity(
            id = 0L,
            name = "Old Bread",
            quantity = 1,
            category = "Bakery",
            location = "Pantry",
            expiryTimestamp = now - 1_000L,
            createdAt = now - 5_000L,
            updatedAt = now - 2_000L
        )

        val freshEntity = FoodItemEntity(
            id = 0L,
            name = "Fresh Bread",
            quantity = 1,
            category = "Bakery",
            location = "Pantry",
            expiryTimestamp = now + 10_000L,
            createdAt = now,
            updatedAt = now
        )

        fakeDao.upsertItem(expiredEntity)
        fakeDao.upsertItem(freshEntity)

        val expired = repository.getExpiredItemsSnapshot(now)

        assertEquals(1, expired.size)
        assertEquals("Old Bread", expired.first().name)
    }

    /**
     * Fake implementation of [FoodItemDao] backed by an in-memory list.
     */
    private class FakeFoodItemDao : FoodItemDao {

        // In-memory storage for item entities.
        private val items: MutableList<FoodItemEntity> = mutableListOf()

        // Reactive stream that mirrors the stored list.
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
     * Stub implementation of [RecipeApiService] that returns empty lists.
     */
    private class StubRecipeApiService : RecipeApiService {

        /**
         * Returns an empty list for all ingredient requests.
         */
        override suspend fun getRecipesByIngredients(
            ingredients: String,
            limit: Int
        ): List<RecipeDto> {
            return emptyList()
        }
    }
}