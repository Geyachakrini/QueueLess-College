package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    @Query("SELECT * FROM food_items ORDER BY category ASC, name ASC")
    fun observeAllItems(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getById(itemId: String): FoodItemEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<FoodItemEntity>)

    @Query("UPDATE food_items SET isAvailable = :available WHERE itemId = :itemId")
    suspend fun setAvailable(itemId: String, available: Boolean)

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun countItems(): Int
}
