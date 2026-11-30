package com.queueless.college.data.repository

import com.queueless.college.core.AppPreferences
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.model.UserRole
import kotlinx.coroutines.delay

/**
 * Local Demo Preview repository used ONLY when `app/google-services.json` is not yet configured.
 * Clearly flagged as demo data so UI navigation and role-based dashboards can be evaluated
 * without misrepresenting local previews as live Firebase backend responses.
 */
class DemoAuthRepository(
    private val prefs: AppPreferences
) : AuthRepository {

    override val isFirebaseConnected: Boolean = false

    private val registeredDemoUsers = mutableMapOf<String, Pair<String, UserProfile>>(
        "student@college.edu" to ("student123" to demoProfileFor(UserRole.STUDENT)),
        "staff@college.edu" to ("staff123" to demoProfileFor(UserRole.STAFF)),
        "admin@college.edu" to ("admin123" to demoProfileFor(UserRole.ADMIN))
    )

    override suspend fun getCurrentUserProfile(): UserProfile? {
        val savedRole = prefs.demoRole ?: return null
        return demoProfileFor(UserRole.fromRaw(savedRole))
    }

    override suspend fun signIn(email: String, password: String): AuthOutcome<UserProfile> {
        delay(350)
        val normalized = email.trim().lowercase()
        val entry = registeredDemoUsers[normalized]
            ?: return AuthOutcome.Error(
                "Demo Mode: use student@college.edu / student123 (or Quick Demo buttons below), or connect Firebase."
            )
        if (entry.first != password) {
            return AuthOutcome.Error("Incorrect demo password.")
        }
        prefs.demoRole = entry.second.role.firestoreValue
        return AuthOutcome.Success(entry.second)
    }

    override suspend fun registerStudent(request: RegistrationRequest): AuthOutcome<UserProfile> {
        delay(400)
        val emailKey = request.email.trim().lowercase()
        if (registeredDemoUsers.containsKey(emailKey)) {
            return AuthOutcome.Error("An account with this email already exists in Demo Mode.")
        }
        val profile = UserProfile(
            userId = "demo_${emailKey.hashCode()}",
            name = request.fullName.trim(),
            email = request.email.trim(),
            studentId = request.studentId.trim().uppercase(),
            department = request.department.trim(),
            semester = request.semester.trim(),
            role = UserRole.STUDENT,
            isActive = true,
            isDemoAccount = true
        )
        registeredDemoUsers[emailKey] = request.password to profile
        prefs.demoRole = UserRole.STUDENT.firestoreValue
        return AuthOutcome.Success(profile)
    }

    override suspend fun sendPasswordReset(email: String): AuthOutcome<Unit> {
        delay(300)
        return AuthOutcome.Success(Unit)
    }

    override suspend fun signInDemoRole(role: UserRole): AuthOutcome<UserProfile> {
        delay(200)
        prefs.demoRole = role.firestoreValue
        return AuthOutcome.Success(demoProfileFor(role))
    }

    override fun signOut() {
        prefs.clearDemoSession()
    }

    private fun demoProfileFor(role: UserRole): UserProfile = when (role) {
        UserRole.STUDENT -> UserProfile(
            userId = "demo_student_01",
            name = "Aarav Sharma",
            email = "student@college.edu",
            studentId = "CS24B1024",
            department = "Computer Science",
            semester = "Semester 4",
            role = UserRole.STUDENT,
            isDemoAccount = true
        )
        UserRole.STAFF -> UserProfile(
            userId = "demo_staff_01",
            name = "Priya Nair",
            email = "staff@college.edu",
            studentId = "STF-ADM-07",
            department = "Administration & Exam Cell",
            semester = "Counter A2",
            role = UserRole.STAFF,
            assignedServiceId = "admin_certificates",
            isDemoAccount = true
        )
        UserRole.ADMIN -> UserProfile(
            userId = "demo_admin_01",
            name = "Dr. Vikram Rao",
            email = "admin@college.edu",
            studentId = "ADM-001",
            department = "Campus Operations",
            semester = "Administrator",
            role = UserRole.ADMIN,
            isDemoAccount = true
        )
    }
}
