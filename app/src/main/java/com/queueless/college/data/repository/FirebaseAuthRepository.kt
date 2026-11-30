package com.queueless.college.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.model.UserRole
import kotlinx.coroutines.tasks.await

/**
 * Production Firebase Authentication + Firestore user profile repository.
 * Role is always resolved from server-controlled Firestore `/users/{uid}`
 * and never chosen by the student client during registration.
 */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    override val isFirebaseConnected: Boolean = true

    override suspend fun getCurrentUserProfile(): UserProfile? {
        val currentUser = auth.currentUser ?: return null
        return fetchProfile(currentUser.uid)
    }

    override suspend fun signIn(email: String, password: String): AuthOutcome<UserProfile> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid
                ?: return AuthOutcome.Error("Authentication succeeded without a valid user ID.")
            val profile = fetchProfile(uid)
                ?: return AuthOutcome.Error("Account profile not found in campus directory.")
            if (!profile.isActive) {
                auth.signOut()
                return AuthOutcome.Error("This account is currently deactivated. Contact Admin.")
            }
            AuthOutcome.Success(profile)
        } catch (e: Exception) {
            AuthOutcome.Error(e.localizedMessage ?: "Unable to sign in. Check credentials.")
        }
    }

    override suspend fun registerStudent(request: RegistrationRequest): AuthOutcome<UserProfile> {
        return try {
            val result = auth.createUserWithEmailAndPassword(
                request.email.trim(),
                request.password
            ).await()
            val uid = result.user?.uid
                ?: return AuthOutcome.Error("Registration failed to create a user ID.")

            val profileData = hashMapOf(
                "userId" to uid,
                "name" to request.fullName.trim(),
                "email" to request.email.trim(),
                "studentId" to request.studentId.trim().uppercase(),
                "department" to request.department.trim(),
                "semester" to request.semester.trim(),
                "role" to UserRole.STUDENT.firestoreValue,
                "isActive" to true,
                "createdAt" to Timestamp.now()
            )
            firestore.collection(USERS_COLLECTION).document(uid).set(profileData).await()

            AuthOutcome.Success(
                UserProfile(
                    userId = uid,
                    name = request.fullName.trim(),
                    email = request.email.trim(),
                    studentId = request.studentId.trim().uppercase(),
                    department = request.department.trim(),
                    semester = request.semester.trim(),
                    role = UserRole.STUDENT,
                    isActive = true,
                    isDemoAccount = false
                )
            )
        } catch (e: Exception) {
            AuthOutcome.Error(e.localizedMessage ?: "Unable to register account.")
        }
    }

    override suspend fun sendPasswordReset(email: String): AuthOutcome<Unit> {
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            AuthOutcome.Success(Unit)
        } catch (e: Exception) {
            AuthOutcome.Error(e.localizedMessage ?: "Failed to send password reset email.")
        }
    }

    override suspend fun signInDemoRole(role: UserRole): AuthOutcome<UserProfile> {
        return AuthOutcome.Error("Demo quick-login is disabled when live Firebase is connected.")
    }

    override fun signOut() {
        auth.signOut()
    }

    private suspend fun fetchProfile(uid: String): UserProfile? {
        val doc = firestore.collection(USERS_COLLECTION).document(uid).get().await()
        if (!doc.exists()) return null
        return UserProfile(
            userId = doc.getString("userId") ?: uid,
            name = doc.getString("name") ?: "",
            email = doc.getString("email") ?: "",
            studentId = doc.getString("studentId") ?: "",
            department = doc.getString("department") ?: "",
            semester = doc.getString("semester") ?: "",
            role = UserRole.fromRaw(doc.getString("role")),
            assignedServiceId = doc.getString("assignedServiceId"),
            isActive = doc.getBoolean("isActive") ?: true,
            isDemoAccount = false
        )
    }

    private companion object {
        const val USERS_COLLECTION = "users"
    }
}
