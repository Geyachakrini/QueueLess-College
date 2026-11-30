package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val studentId: String,
    val department: String,
    val semester: String,
    val role: String,
    val assignedServiceId: String? = null,
    val rewardPoints: Int = 120,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
