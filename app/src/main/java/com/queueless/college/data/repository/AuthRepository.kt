package com.queueless.college.data.repository

import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.model.UserRole

data class RegistrationRequest(
    val fullName: String,
    val email: String,
    val studentId: String,
    val department: String,
    val semester: String,
    val password: String
)

sealed interface AuthOutcome<out T> {
    data class Success<T>(val data: T) : AuthOutcome<T>
    data class Error(val message: String) : AuthOutcome<Nothing>
}

interface AuthRepository {
    val isFirebaseConnected: Boolean

    suspend fun getCurrentUserProfile(): UserProfile?

    suspend fun signIn(email: String, password: String): AuthOutcome<UserProfile>

    suspend fun registerStudent(request: RegistrationRequest): AuthOutcome<UserProfile>

    suspend fun sendPasswordReset(email: String): AuthOutcome<Unit>

    suspend fun signInDemoRole(role: UserRole): AuthOutcome<UserProfile>

    fun signOut()
}
