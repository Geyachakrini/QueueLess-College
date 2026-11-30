package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey val itemId: String,
    val name: String,
    val description: String,
    val priceInr: Int,
    val category: String, // "Meals", "Snacks", "Beverages"
    val isVeg: Boolean,
    val prepMinutes: Int,
    val isAvailable: Boolean = true
)
