package com.queueless.college.data.model

/**
 * Strongly typed application roles matching Firestore `/users/{uid}.role`
 * and Firebase Custom Claims.
 */
enum class UserRole(val firestoreValue: String) {
    STUDENT("student"),
    STAFF("staff"),
    ADMIN("admin");

    companion object {
        fun fromRaw(raw: String?): UserRole {
            return entries.firstOrNull {
                it.firestoreValue.equals(raw?.trim(), ignoreCase = true)
            } ?: STUDENT
        }
    }
}
