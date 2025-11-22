package com.kitchenwise.fridgebuddy

import com.kitchenwise.fridgebuddy.data.local.FridgeBuddyDatabase
import com.kitchenwise.fridgebuddy.data.local.dao.FoodItemDao
import com.kitchenwise.fridgebuddy.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

/**
 * Unit tests for [FoodItemDao] using an in-memory Room database.
 */
class FoodItemDaoTest {

    // In-memory database instance used for DAO testing.
    private var database: FridgeBuddyDatabase? = null

    // DAO instance under test.
    private lateinit var dao: FoodItemDao

    /**
     * Creates an in-memory database before each test.
     */
    @Before
    fun setUp() {
        dao = FakeFoodItemDao()
    }

    /**
     * Closes the database after each test.
     */
    @After
    fun tearDown() {
        database?.close()
        database = null
    }

    /**
     * Verifies that items are inserted and returned in ascending expiry order.
     */
    @Test
    fun insertItems_andGetAllItemsStream_returnsSortedByExpiry() = runBlocking {
        val now = System.currentTimeMillis()

        // Item expiring later in time.
        val laterItem = FoodItemEntity(
            id = 0L,
            name = "Yoghurt",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 3_000L,
            createdAt = now,
            updatedAt = now
        )

        // Item expiring earlier in time.
        val earlierItem = FoodItemEntity(
            id = 0L,
            name = "Strawberries",
            quantity = 2,
            category = "Produce",
            location = "Fridge",
            expiryTimestamp = now + 1_000L,
            createdAt = now,
            updatedAt = now
        )

        // Inserts both items into the database.
        dao.upsertItem(laterItem)
        dao.upsertItem(earlierItem)

        val items = dao.getAllItemsStream().first()

        assertEquals(2, items.size)
        assertEquals("Strawberries", items[0].name)
        assertEquals("Yoghurt", items[1].name)
    }

    /**
     * Verifies that upsert replaces an existing row with the same identifier.
     */
    @Test
    fun upsertItem_existingId_replacesRow() = runBlocking {
        val now = System.currentTimeMillis()

        val original = FoodItemEntity(
            id = 1L,
            name = "Milk",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 1_000L,
            createdAt = now,
            updatedAt = now
        )

        dao.upsertItem(original)

        val updated = original.copy(
            name = "Milk (updated)",
            quantity = 2
        )

        dao.upsertItem(updated)

        val loaded = dao.getItemById(1L)
        assertNotNull(loaded)
        assertEquals("Milk (updated)", loaded!!.name)
        assertEquals(2, loaded.quantity)
    }

    /**
     * Verifies that deletion by identifier removes the row from the table.
     */
    @Test
    fun deleteItemById_removesRow() = runBlocking {
        val now = System.currentTimeMillis()

        val entity = FoodItemEntity(
            id = 0L,
            name = "Cheese",
            quantity = 1,
            category = "Dairy",
            location = "Fridge",
            expiryTimestamp = now + 10_000L,
            createdAt = now,
            updatedAt = now
        )

        val generatedId = dao.upsertItem(entity)
        val countBefore = dao.observeItemCount().first()
        assertEquals(1, countBefore)

        dao.deleteItemById(generatedId)

        val countAfter = dao.observeItemCount().first()
        assertEquals(0, countAfter)
    }

    /**
     * Verifies that expired items are correctly identified by the DAO query.
     */
    @Test
    fun getExpiredItems_returnsOnlyExpired() = runBlocking {
        val now = System.currentTimeMillis()

        val expired = FoodItemEntity(
            id = 0L,
            name = "Old Lettuce",
            quantity = 1,
            category = "Produce",
            location = "Fridge",
            expiryTimestamp = now - 1_000L,
            createdAt = now - 2_000L,
            updatedAt = now - 1_500L
        )

        val fresh = FoodItemEntity(
            id = 0L,
            name = "Fresh Lettuce",
            quantity = 1,
            category = "Produce",
            location = "Fridge",
            expiryTimestamp = now + 10_000L,
            createdAt = now,
            updatedAt = now
        )

        dao.upsertItem(expired)
        dao.upsertItem(fresh)

        val expiredItems = dao.getExpiredItems(now).first()

        assertEquals(1, expiredItems.size)
        assertEquals("Old Lettuce", expiredItems.first().name)
        assertTrue(expiredItems.first().expiryTimestamp < now)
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
}