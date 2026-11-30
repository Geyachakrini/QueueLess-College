package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admin_tokens")
data class AdminTokenEntity(
    @PrimaryKey val tokenId: String,
    val userId: String,
    val studentName: String,
    val studentId: String,
    val serviceId: String,
    val serviceName: String,
    val counterName: String,
    val tokenNumber: String,
    val sequenceNumber: Int,
    val tokenStatus: String, // "WAITING", "CALLED", "COMPLETED", "SKIPPED", "CANCELLED"
    val applicationStatus: String, // "SUBMITTED", "UNDER_REVIEW", "APPROVED", "COMPLETED", "CANCELLED"
    val notes: String,
    val qrPayload: String,
    val createdAt: Long,
    val calledAt: Long? = null,
    val completedAt: Long? = null
)
