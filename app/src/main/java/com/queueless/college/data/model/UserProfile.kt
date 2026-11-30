package com.queueless.college.data.model

/**
 * Core authenticated user profile stored locally in Room SQLite (and compatible with Firestore `users`).
 */
data class UserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val studentId: String = "",
    val department: String = "",
    val semester: String = "",
    val role: UserRole = UserRole.STUDENT,
    val assignedServiceId: String? = null,
    val rewardPoints: Int = 120,
    val isActive: Boolean = true,
    val isDemoAccount: Boolean = false
)
