package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.ActivityItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeAllForUser(userId: String): Flow<List<ActivityItemEntity>>

    @Query(
        "SELECT * FROM activities WHERE userId = :userId " +
            "AND status IN ('WAITING', 'CALLED', 'PREPARING', 'READY') " +
            "ORDER BY updatedAt DESC"
    )
    fun observeActiveForUser(userId: String): Flow<List<ActivityItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ActivityItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ActivityItemEntity)

    @Query("UPDATE activities SET status = :newStatus, updatedAt = :updatedAt WHERE activityId = :activityId")
    suspend fun updateStatus(activityId: String, newStatus: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM activities WHERE userId = :userId")
    suspend fun countForUser(userId: String): Int
}
