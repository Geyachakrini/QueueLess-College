package com.queueless.college.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admin_services")
data class AdminServiceEntity(
    @PrimaryKey val serviceId: String,
    val departmentName: String,
    val serviceName: String,
    val description: String,
    val avgDurationMinutes: Int,
    val requiredDocumentsCsv: String,
    val counterName: String,
    val prefix: String,
    val isCounterOpen: Boolean = true
) {
    fun requiredDocumentsList(): List<String> =
        requiredDocumentsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}
