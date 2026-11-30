package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.AdminTokenEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminTokenDao {
    @Query("SELECT * FROM admin_tokens ORDER BY createdAt ASC")
    fun observeAllTokens(): Flow<List<AdminTokenEntity>>

    @Query("SELECT * FROM admin_tokens WHERE serviceId = :serviceId ORDER BY sequenceNumber ASC")
    fun observeTokensForService(serviceId: String): Flow<List<AdminTokenEntity>>

    @Query("SELECT * FROM admin_tokens WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTokensForUser(userId: String): Flow<List<AdminTokenEntity>>

    @Query(
        "SELECT * FROM admin_tokens WHERE userId = :userId AND serviceId = :serviceId " +
            "AND tokenStatus IN ('WAITING', 'CALLED') LIMIT 1"
    )
    suspend fun findActiveTokenForUserAndService(userId: String, serviceId: String): AdminTokenEntity?

    @Query("SELECT COALESCE(MAX(sequenceNumber), 0) FROM admin_tokens WHERE serviceId = :serviceId")
    suspend fun getMaxSequenceForService(serviceId: String): Int

    @Query(
        "SELECT * FROM admin_tokens WHERE tokenStatus = 'WAITING' " +
            "ORDER BY createdAt ASC LIMIT 1"
    )
    suspend fun findNextWaitingToken(): AdminTokenEntity?

    @Query(
        "SELECT * FROM admin_tokens WHERE tokenStatus = 'CALLED' " +
            "ORDER BY calledAt DESC LIMIT 1"
    )
    suspend fun findCurrentlyCalledToken(): AdminTokenEntity?

    @Query(
        "SELECT * FROM admin_tokens WHERE qrPayload = :query " +
            "OR UPPER(tokenNumber) = UPPER(:query) LIMIT 1"
    )
    suspend fun findByQrOrTokenNumber(query: String): AdminTokenEntity?

    @Query("SELECT * FROM admin_tokens WHERE tokenId = :tokenId LIMIT 1")
    suspend fun findById(tokenId: String): AdminTokenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(token: AdminTokenEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tokens: List<AdminTokenEntity>)

    @Query("SELECT COUNT(*) FROM admin_tokens")
    suspend fun countAll(): Int
}
