package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val notificationId: String,
    val userId: String,
    val title: String,
    val message: String,
    val module: String, // "ADMIN", "CANTEEN", "LIBRARY", "SYSTEM"
    val isRead: Boolean = false,
    val createdAt: Long
)
