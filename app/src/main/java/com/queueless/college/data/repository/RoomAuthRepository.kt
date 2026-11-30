package com.queueless.college.data.repository

import com.queueless.college.core.AppPreferences
import com.queueless.college.core.PasswordHasher
import com.queueless.college.data.local.LocalDataSeeder
import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.local.entity.UserEntity
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.model.UserRole
import java.util.UUID

/**
 * Local Room SQLite authentication repository.
 * Provides persistent user accounts, SHA-256 password verification,
 * and instant role switching for offline/local campus demos.
 */
class RoomAuthRepository(
    private val db: QueueLessDatabase,
    private val prefs: AppPreferences
) : AuthRepository {

    override val isFirebaseConnected: Boolean = false

    override suspend fun getCurrentUserProfile(): UserProfile? {
        LocalDataSeeder.ensureSeeded(db)
        val savedId = prefs.activeUserId ?: return null
        return db.userDao().findById(savedId)?.toDomain()
    }

    override suspend fun signIn(email: String, password: String): AuthOutcome<UserProfile> {
        LocalDataSeeder.ensureSeeded(db)
        val cleanEmail = email.trim()
        val entity = db.userDao().findByEmail(cleanEmail)
            ?: return AuthOutcome.Error("No campus account found for $cleanEmail. Tap Create account or use Quick Access.")

        if (!PasswordHasher.verify(password, entity.email, entity.passwordHash)) {
            return AuthOutcome.Error("Incorrect password. Please try again.")
        }
        if (!entity.isActive) {
            return AuthOutcome.Error("Account deactivated. Contact Campus Admin.")
        }

        prefs.activeUserId = entity.userId
        if (entity.role == UserRole.STUDENT.firestoreValue) {
            LocalDataSeeder.seedStudentHubIfEmpty(db, entity.userId)
        }
        return AuthOutcome.Success(entity.toDomain())
    }

    override suspend fun registerStudent(request: RegistrationRequest): AuthOutcome<UserProfile> {
        LocalDataSeeder.ensureSeeded(db)
        val cleanEmail = request.email.trim()
        if (db.userDao().findByEmail(cleanEmail) != null) {
            return AuthOutcome.Error("An account with $cleanEmail already exists. Please sign in.")
        }

        val uid = "usr_${UUID.randomUUID().toString().take(8)}"
        val entity = UserEntity(
            userId = uid,
            name = request.fullName.trim(),
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(request.password, cleanEmail),
            studentId = request.studentId.trim().uppercase(),
            department = request.department.trim(),
            semester = request.semester.trim(),
            role = UserRole.STUDENT.firestoreValue,
            rewardPoints = 50,
            isActive = true,
            createdAt = System.currentTimeMillis()
        )
        db.userDao().insert(entity)
        LocalDataSeeder.seedStudentHubIfEmpty(db, uid)
        prefs.activeUserId = uid
        return AuthOutcome.Success(entity.toDomain())
    }

    override suspend fun sendPasswordReset(email: String): AuthOutcome<Unit> {
        LocalDataSeeder.ensureSeeded(db)
        val existing = db.userDao().findByEmail(email.trim())
            ?: return AuthOutcome.Error("No registered campus account matches ${email.trim()}.")
        return AuthOutcome.Success(Unit)
    }

    override suspend fun signInDemoRole(role: UserRole): AuthOutcome<UserProfile> {
        LocalDataSeeder.ensureSeeded(db)
        val entity = db.userDao().findFirstByRole(role.firestoreValue)
            ?: return AuthOutcome.Error("Demo account for ${role.name} unavailable.")
        prefs.activeUserId = entity.userId
        if (role == UserRole.STUDENT) {
            LocalDataSeeder.seedStudentHubIfEmpty(db, entity.userId)
        }
        return AuthOutcome.Success(entity.toDomain())
    }

    suspend fun createStaffAccount(
        name: String,
        email: String,
        staffId: String,
        department: String,
        password: String
    ): AuthOutcome<UserProfile> {
        LocalDataSeeder.ensureSeeded(db)
        val cleanEmail = email.trim()
        if (db.userDao().findByEmail(cleanEmail) != null) {
            return AuthOutcome.Error("An account with $cleanEmail already exists.")
        }
        val uid = "stf_${UUID.randomUUID().toString().take(8)}"
        val entity = UserEntity(
            userId = uid,
            name = name.trim(),
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(password, cleanEmail),
            studentId = staffId.trim().uppercase(),
            department = department.trim(),
            semester = "Assigned Counter",
            role = UserRole.STAFF.firestoreValue,
            assignedServiceId = "srv_bonafide",
            rewardPoints = 0,
            isActive = true,
            createdAt = System.currentTimeMillis()
        )
        db.userDao().insert(entity)
        return AuthOutcome.Success(entity.toDomain())
    }

    override fun signOut() {
        prefs.clearSession()
    }

    private fun UserEntity.toDomain(): UserProfile = UserProfile(
        userId = userId,
        name = name,
        email = email,
        studentId = studentId,
        department = department,
        semester = semester,
        role = UserRole.fromRaw(role),
        assignedServiceId = assignedServiceId,
        rewardPoints = rewardPoints,
        isActive = isActive,
        isDemoAccount = false
    )
}
