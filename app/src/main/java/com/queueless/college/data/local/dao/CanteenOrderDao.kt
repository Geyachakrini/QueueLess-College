package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.CanteenOrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CanteenOrderDao {
    @Query("SELECT * FROM canteen_orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<CanteenOrderEntity>>

    @Query("SELECT COALESCE(MAX(sequenceNumber), 100) FROM canteen_orders")
    suspend fun getMaxSequence(): Int

    @Query("SELECT * FROM canteen_orders WHERE orderId = :orderId LIMIT 1")
    suspend fun findById(orderId: String): CanteenOrderEntity?

    @Query(
        "SELECT * FROM canteen_orders WHERE qrPayload = :query " +
            "OR UPPER(orderNumber) = UPPER(:query) " +
            "OR UPPER(orderNumber) = UPPER('#' || :query) LIMIT 1"
    )
    suspend fun findByQrOrOrderNumber(query: String): CanteenOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(order: CanteenOrderEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(orders: List<CanteenOrderEntity>)

    @Query("SELECT COUNT(*) FROM canteen_orders")
    suspend fun countAll(): Int
}
