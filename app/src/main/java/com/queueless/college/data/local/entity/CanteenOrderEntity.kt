package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "canteen_orders")
data class CanteenOrderEntity(
    @PrimaryKey val orderId: String,
    val orderNumber: String,
    val sequenceNumber: Int,
    val userId: String,
    val studentName: String,
    val studentId: String,
    val itemsSummary: String,
    val totalAmountInr: Int,
    val paymentMode: String = "Pay at Counter",
    val pickupSlot: String,
    val orderStatus: String, // "PLACED", "ACCEPTED", "PREPARING", "READY", "COLLECTED", "REJECTED", "CANCELLED"
    val estimatedMinutes: Int,
    val qrPayload: String,
    val createdAt: Long,
    val updatedAt: Long
)
