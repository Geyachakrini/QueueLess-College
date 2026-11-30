package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityItemEntity(
    @PrimaryKey val activityId: String,
    val userId: String,
    val module: String, // "ADMIN", "CANTEEN", "LIBRARY"
    val title: String,
    val referenceCode: String,
    val status: String, // "WAITING", "PREPARING", "READY", "COMPLETED", "CANCELLED"
    val subtitle: String,
    val estimatedMinutes: Int,
    val qrPayload: String,
    val createdAt: Long,
    val updatedAt: Long
)
