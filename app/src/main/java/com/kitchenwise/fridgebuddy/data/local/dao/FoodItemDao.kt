package com.kitchenwise.fridgebuddy.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kitchenwise.fridgebuddy.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for [FoodItemEntity].
 *
 * This interface defines all SQL operations related to the food_items table.
 */
@Dao
interface FoodItemDao {

    /**
     * Returns a reactive stream of all items ordered by expiry date.
     *
     * The returned [Flow] emits a new list whenever the underlying table changes.
     *
     * @return flow of all [FoodItemEntity] rows ordered by expiry.
     */
    @Query(
        """
        SELECT * FROM food_items
        ORDER BY expiry_timestamp ASC
        """
    )
    fun getAllItemsStream(): Flow<List<FoodItemEntity>>

    /**
     * Loads a single item by its identifier.
     *
     * @param id primary key value to look up.
     * @return the matching [FoodItemEntity] or null if no row exists.
     */
    @Query(
        """
        SELECT * FROM food_items
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun getItemById(id: Long): FoodItemEntity?

    /**
     * Inserts or replaces a single item in the table.
     *
     * The REPLACE strategy ensures that conflicts on primary key result in an update.
     *
     * @param item entity to be persisted.
     * @return the row identifier assigned by the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: FoodItemEntity): Long

    /**
     * Deletes a specific item instance from the table.
     *
     * @param item entity row to remove.
     */
    @Delete
    suspend fun deleteItem(item: FoodItemEntity)

    /**
     * Deletes an item by identifier without loading it first.
     *
     * This operation is suitable when only the primary key is known.
     *
     * @param id primary key of the row to delete.
     */
    @Query(
        """
        DELETE FROM food_items
        WHERE id = :id
        """
    )
    suspend fun deleteItemById(id: Long)

    /**
     * Returns a stream of items expiring within a specified window.
     *
     * Both boundary parameters are inclusive, which supports queries
     * for soon-to-expire and recently expired item sets.
     *
     * @param fromTimestamp lower bound of the expiry range in epoch milliseconds.
     * @param toTimestamp upper bound of the expiry range in epoch milliseconds.
     * @return flow of matching [FoodItemEntity] rows ordered by expiry.
     */
    @Query(
        """
        SELECT * FROM food_items
        WHERE expiry_timestamp BETWEEN :fromTimestamp AND :toTimestamp
        ORDER BY expiry_timestamp ASC
        """
    )
    fun getItemsExpiringBetween(
        fromTimestamp: Long,
        toTimestamp: Long
    ): Flow<List<FoodItemEntity>>

    /**
     * Returns a stream of all items that are already expired.
     *
     * @param currentTimeMillis current time in epoch milliseconds.
     * @return flow of expired [FoodItemEntity] rows.
     */
    @Query(
        """
        SELECT * FROM food_items
        WHERE expiry_timestamp < :currentTimeMillis
        ORDER BY expiry_timestamp ASC
        """
    )
    fun getExpiredItems(
        currentTimeMillis: Long
    ): Flow<List<FoodItemEntity>>

    /**
     * Observes the total number of items currently stored in the table.
     *
     * This query supports simple statistics and dashboard views.
     *
     * @return flow of row count values.
     */
    @Query(
        """
        SELECT COUNT(*) FROM food_items
        """
    )
    fun observeItemCount(): Flow<Int>
}