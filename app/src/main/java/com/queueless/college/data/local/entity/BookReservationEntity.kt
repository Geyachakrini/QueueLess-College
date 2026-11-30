package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_reservations")
data class BookReservationEntity(
    @PrimaryKey val reservationId: String,
    val reservationCode: String,
    val sequenceNumber: Int,
    val bookId: String,
    val bookTitle: String,
    val shelfLocation: String,
    val userId: String,
    val studentName: String,
    val studentId: String,
    val status: String, // "RESERVED", "WAITLISTED", "ISSUED", "RETURNED", "CANCELLED"
    val dueDateText: String,
    val qrPayload: String,
    val createdAt: Long,
    val updatedAt: Long
)
