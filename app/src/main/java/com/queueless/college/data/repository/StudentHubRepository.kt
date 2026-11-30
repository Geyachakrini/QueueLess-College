package com.queueless.college.data.repository

import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Shared student hub repository for Phase 2 unified activities and notifications,
 * backed reactively by Room SQLite.
 */
class StudentHubRepository(private val db: QueueLessDatabase) {

    fun observeActiveActivities(userId: String): Flow<List<ActivityItemEntity>> =
        db.activityDao().observeActiveForUser(userId)

    fun observeAllActivities(userId: String): Flow<List<ActivityItemEntity>> =
        db.activityDao().observeAllForUser(userId)

    fun observeNotifications(userId: String): Flow<List<NotificationEntity>> =
        db.notificationDao().observeForUser(userId)

    fun observeUnreadCount(userId: String): Flow<Int> =
        db.notificationDao().observeUnreadCount(userId)

    suspend fun cancelActivity(activityId: String) {
        val now = System.currentTimeMillis()
        db.activityDao().updateStatus(
            activityId = activityId,
            newStatus = "CANCELLED",
            updatedAt = now
        )
        if (activityId.startsWith("act_tok_")) {
            val tokenId = activityId.removePrefix("act_tok_")
            val token = db.adminTokenDao().findById(tokenId)
            if (token != null && token.tokenStatus in setOf("WAITING", "SKIPPED")) {
                db.adminTokenDao().upsert(
                    token.copy(tokenStatus = "CANCELLED", applicationStatus = "CANCELLED")
                )
            }
        }
    }

    suspend fun markNotificationRead(notificationId: String) {
        db.notificationDao().markRead(notificationId)
    }

    suspend fun markAllNotificationsRead(userId: String) {
        db.notificationDao().markAllRead(userId)
    }

    suspend fun createQuickActivity(
        userId: String,
        module: String,
        title: String,
        referenceCode: String,
        status: String,
        subtitle: String,
        estimatedMinutes: Int
    ) {
        val now = System.currentTimeMillis()
        val id = "act_${UUID.randomUUID().toString().take(8)}"
        db.activityDao().upsert(
            ActivityItemEntity(
                activityId = id,
                userId = userId,
                module = module,
                title = title,
                referenceCode = referenceCode,
                status = status,
                subtitle = subtitle,
                estimatedMinutes = estimatedMinutes,
                qrPayload = "QLC:$module:$referenceCode:$userId",
                createdAt = now,
                updatedAt = now
            )
        )
        db.notificationDao().insertAll(
            listOf(
                NotificationEntity(
                    notificationId = "noti_${UUID.randomUUID().toString().take(8)}",
                    userId = userId,
                    title = "$title ($referenceCode)",
                    message = "$subtitle — Track live status in My Active Activities.",
                    module = module,
                    isRead = false,
                    createdAt = now
                )
            )
        )
    }
}
