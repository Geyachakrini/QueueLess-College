package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun findById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeById(userId: String): Flow<UserEntity?>

    @Query("UPDATE users SET rewardPoints = rewardPoints + :delta WHERE userId = :userId")
    suspend fun addRewardPoints(userId: String, delta: Int)

    @Query("SELECT * FROM users WHERE role = :role LIMIT 1")
    suspend fun findFirstByRole(role: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(users: List<UserEntity>)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}
