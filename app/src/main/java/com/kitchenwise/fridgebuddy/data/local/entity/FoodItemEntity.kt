package com.kitchenwise.fridgebuddy.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kitchenwise.fridgebuddy.domain.model.FoodItem

/**
 * Represents the Room database entity for a food item.
 *
 * This type captures the persisted state stored in the local SQLite table.
 */
@Entity(tableName = "food_items")
data class FoodItemEntity(

    // Primary key for the row, assigned automatically for new records.
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    // Name column storing the human readable item label.
    @ColumnInfo(name = "name")
    val name: String,

    // Integer column capturing the available quantity.
    @ColumnInfo(name = "quantity")
    val quantity: Int,

    // String column grouping items into broad categories.
    @ColumnInfo(name = "category")
    val category: String,

    // String column describing the storage location, such as fridge or pantry.
    @ColumnInfo(name = "location")
    val location: String,

    // Expiry timestamp column stored as Unix epoch milliseconds.
    @ColumnInfo(name = "expiry_timestamp")
    val expiryTimestamp: Long,

    // Creation timestamp column in Unix epoch milliseconds.
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    // Last update timestamp column in Unix epoch milliseconds.
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)

/**
 * Converts a [FoodItemEntity] instance into the corresponding domain model.
 *
 * This function keeps Room-specific details inside the data layer
 * and provides a clean representation for business logic.
 *
 * @return domain level [FoodItem] constructed from this entity.
 */
fun FoodItemEntity.toDomain(): FoodItem {
    // Maps all primitive fields directly and lifts the identifier into a nullable type.
    return FoodItem(
        id = if (id == 0L) null else id,
        name = name,
        quantity = quantity,
        category = category,
        location = location,
        expiryTimestamp = expiryTimestamp,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * Converts a domain level [FoodItem] into a [FoodItemEntity] for persistence.
 *
 * A null identifier is translated to zero, allowing Room to auto-generate
 * a new primary key during insertion.
 *
 * @return persistence ready [FoodItemEntity] built from the domain object.
 */
fun FoodItem.toEntity(): FoodItemEntity {
    // Normalises the nullable domain identifier into a Room-compatible value.
    val entityId = id ?: 0L
    return FoodItemEntity(
        id = entityId,
        name = name,
        quantity = quantity,
        category = category,
        location = location,
        expiryTimestamp = expiryTimestamp,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}