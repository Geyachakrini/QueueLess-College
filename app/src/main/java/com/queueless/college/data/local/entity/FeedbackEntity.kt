package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback")
data class FeedbackEntity(
    @PrimaryKey val feedbackId: String,
    val userId: String,
    val studentName: String,
    val serviceType: String, // "Administration", "Smart Canteen", "Digital Library"
    val rating: Int, // 1..5
    val comments: String,
    val createdAt: Long
)
