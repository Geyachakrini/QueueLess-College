package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val author: String,
    val subject: String,
    val description: String,
    val shelfLocation: String,
    val totalCopies: Int,
    val availableCopies: Int
)
