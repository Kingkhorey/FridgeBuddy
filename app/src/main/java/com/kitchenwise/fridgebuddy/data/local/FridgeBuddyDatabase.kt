package com.kitchenwise.fridgebuddy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kitchenwise.fridgebuddy.data.local.dao.FoodItemDao
import com.kitchenwise.fridgebuddy.data.local.entity.FoodItemEntity

/**
 * Room database definition for the FridgeBuddy application.
 *
 * This database currently manages a single table of food items but is
 * defined in a way that supports future expansion.
 */
@Database(
    entities = [FoodItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FridgeBuddyDatabase : RoomDatabase() {

    // Data access object for read and write operations on food items.
    abstract fun foodItemDao(): FoodItemDao

    companion object {
        // Logical name for the on-disk database file.
        const val DATABASE_NAME: String = "fridgebuddy.db"
    }
}