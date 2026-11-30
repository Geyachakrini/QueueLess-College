package com.queueless.college.data.repository

import androidx.room.withTransaction
import com.queueless.college.data.local.LocalDataSeeder
import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.AdminServiceEntity
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.data.local.entity.NotificationEntity
import com.queueless.college.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed interface BookingOutcome {
    data class Success(val token: AdminTokenEntity) : BookingOutcome
    data class Error(val message: String) : BookingOutcome
}

/**
 * Shared Administration & Examination queue repository backed by Room transactions.
 * Keeps `admin_tokens`, `activities`, and `notifications` synchronized across Student, Staff, and Admin.
 */
class AdminServiceRepository(private val db: QueueLessDatabase) {

    fun observeServices(): Flow<List<AdminServiceEntity>> =
        db.adminServiceDao().observeAllServices()

    fun observeAllTokens(): Flow<List<AdminTokenEntity>> =
        db.adminTokenDao().observeAllTokens()

    fun observeTokensForService(serviceId: String): Flow<List<AdminTokenEntity>> =
        db.adminTokenDao().observeTokensForService(serviceId)

    suspend fun ensureSeeded() {
        LocalDataSeeder.ensureAdminServicesSeeded(db)
    }

    suspend fun getService(serviceId: String): AdminServiceEntity? =
        db.adminServiceDao().getServiceById(serviceId)

    suspend fun bookToken(
        user: UserProfile,
        serviceId: String,
        notes: String
    ): BookingOutcome {
        LocalDataSeeder.ensureAdminServicesSeeded(db)

        return db.withTransaction {
            val service = db.adminServiceDao().getServiceById(serviceId)
                ?: return@withTransaction BookingOutcome.Error("Selected service no longer exists.")

            if (!service.isCounterOpen) {
                return@withTransaction BookingOutcome.Error(
                    "${service.counterName} is currently closed by Campus Admin."
                )
            }

            val existing = db.adminTokenDao().findActiveTokenForUserAndService(user.userId, serviceId)
            if (existing != null) {
                return@withTransaction BookingOutcome.Error(
                    "You already have an active token (${existing.tokenNumber}) for ${service.serviceName}."
                )
            }

            val nextSeq = db.adminTokenDao().getMaxSequenceForService(serviceId) + 1
            val tokenNumber = "${service.prefix}%03d".format(nextSeq)
            val tokenId = "tok_${UUID.randomUUID().toString().take(8)}"
            val now = System.currentTimeMillis()
            val qrPayload = "QLC:ADMIN:$tokenNumber:${user.userId}"
            val cleanNotes = notes.trim().ifEmpty { "Standard request" }

            val token = AdminTokenEntity(
                tokenId = tokenId,
                userId = user.userId,
                studentName = user.name,
                studentId = user.studentId,
                serviceId = service.serviceId,
                serviceName = service.serviceName,
                counterName = service.counterName,
                tokenNumber = tokenNumber,
                sequenceNumber = nextSeq,
                tokenStatus = "WAITING",
                applicationStatus = "SUBMITTED",
                notes = cleanNotes,
                qrPayload = qrPayload,
                createdAt = now
            )
            db.adminTokenDao().upsert(token)

            db.activityDao().upsert(
                ActivityItemEntity(
                    activityId = "act_tok_$tokenId",
                    userId = user.userId,
                    module = "ADMIN",
                    title = service.serviceName,
                    referenceCode = "Token $tokenNumber",
                    status = "WAITING",
                    subtitle = "${service.counterName} • App: SUBMITTED • $cleanNotes",
                    estimatedMinutes = service.avgDurationMinutes * 2,
                    qrPayload = qrPayload,
                    createdAt = now,
                    updatedAt = now
                )
            )

            db.notificationDao().insertAll(
                listOf(
                    NotificationEntity(
                        notificationId = "noti_${UUID.randomUUID().toString().take(8)}",
                        userId = user.userId,
                        title = "Token $tokenNumber Generated",
                        message = "${service.serviceName} booked at ${service.counterName}. Application status: SUBMITTED.",
                        module = "ADMIN",
                        isRead = false,
                        createdAt = now
                    )
                )
            )

            BookingOutcome.Success(token)
        }
    }

    suspend fun cancelToken(tokenId: String) {
        db.withTransaction {
            val token = db.adminTokenDao().findById(tokenId) ?: return@withTransaction
            if (token.tokenStatus !in setOf("WAITING", "SKIPPED")) return@withTransaction
            val now = System.currentTimeMillis()
            db.adminTokenDao().upsert(
                token.copy(
                    tokenStatus = "CANCELLED",
                    applicationStatus = "CANCELLED"
                )
            )
            db.activityDao().updateStatus("act_tok_$tokenId", "CANCELLED", now)
        }
    }

    suspend fun callNextToken(): AdminTokenEntity? {
        return db.withTransaction {
            val next = db.adminTokenDao().findNextWaitingToken() ?: return@withTransaction null
            val now = System.currentTimeMillis()
            val updated = next.copy(
                tokenStatus = "CALLED",
                applicationStatus = "UNDER_REVIEW",
                calledAt = now
            )
            db.adminTokenDao().upsert(updated)
            syncActivityAndNotify(
                token = updated,
                activityStatus = "CALLED",
                notifTitle = "Your Turn! Token ${updated.tokenNumber} Called",
                notifMessage = "Please proceed to ${updated.counterName} for ${updated.serviceName} with your QR Pass."
            )
            updated
        }
    }

    suspend fun skipToken(tokenId: String) {
        db.withTransaction {
            val token = db.adminTokenDao().findById(tokenId) ?: return@withTransaction
            val updated = token.copy(tokenStatus = "SKIPPED")
            db.adminTokenDao().upsert(updated)
            syncActivityAndNotify(
                token = updated,
                activityStatus = "CANCELLED",
                notifTitle = "Token ${updated.tokenNumber} Skipped",
                notifMessage = "You missed your call at ${updated.counterName}. Staff can recall your token if eligible."
            )
        }
    }

    suspend fun recallToken(tokenId: String) {
        db.withTransaction {
            val token = db.adminTokenDao().findById(tokenId) ?: return@withTransaction
            val now = System.currentTimeMillis()
            val updated = token.copy(
                tokenStatus = "CALLED",
                applicationStatus = "UNDER_REVIEW",
                calledAt = now
            )
            db.adminTokenDao().upsert(updated)
            syncActivityAndNotify(
                token = updated,
                activityStatus = "CALLED",
                notifTitle = "Token ${updated.tokenNumber} Recalled",
                notifMessage = "Report immediately to ${updated.counterName} for ${updated.serviceName}."
            )
        }
    }

    suspend fun completeToken(tokenId: String) {
        db.withTransaction {
            val token = db.adminTokenDao().findById(tokenId) ?: return@withTransaction
            val now = System.currentTimeMillis()
            val updated = token.copy(
                tokenStatus = "COMPLETED",
                applicationStatus = "COMPLETED",
                completedAt = now
            )
            db.adminTokenDao().upsert(updated)
            db.userDao().addRewardPoints(token.userId, 10)
            syncActivityAndNotify(
                token = updated,
                activityStatus = "COMPLETED",
                notifTitle = "${updated.serviceName} Completed (+10 pts)",
                notifMessage = "Token ${updated.tokenNumber} verified at ${updated.counterName}. You earned +10 Campus Points!"
            )
        }
    }

    suspend fun verifyQrOrTokenCode(rawInput: String): AdminTokenEntity? {
        return db.adminTokenDao().findByQrOrTokenNumber(rawInput.trim())
    }

    suspend fun setCounterOpen(serviceId: String, isOpen: Boolean) {
        db.adminServiceDao().setCounterOpen(serviceId, isOpen)
    }

    private suspend fun syncActivityAndNotify(
        token: AdminTokenEntity,
        activityStatus: String,
        notifTitle: String,
        notifMessage: String
    ) {
        val now = System.currentTimeMillis()
        db.activityDao().upsert(
            ActivityItemEntity(
                activityId = "act_tok_${token.tokenId}",
                userId = token.userId,
                module = "ADMIN",
                title = token.serviceName,
                referenceCode = "Token ${token.tokenNumber}",
                status = activityStatus,
                subtitle = "${token.counterName} • App: ${token.applicationStatus} • ${token.notes}",
                estimatedMinutes = 0,
                qrPayload = token.qrPayload,
                createdAt = token.createdAt,
                updatedAt = now
            )
        )
        db.notificationDao().insertAll(
            listOf(
                NotificationEntity(
                    notificationId = "noti_${UUID.randomUUID().toString().take(8)}",
                    userId = token.userId,
                    title = notifTitle,
                    message = notifMessage,
                    module = "ADMIN",
                    isRead = false,
                    createdAt = now
                )
            )
        )
    }
}
