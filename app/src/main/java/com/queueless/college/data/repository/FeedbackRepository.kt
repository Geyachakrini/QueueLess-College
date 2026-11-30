package com.queueless.college.data.repository

import androidx.room.withTransaction
import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.local.entity.FeedbackEntity
import com.queueless.college.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class FeedbackRepository(private val db: QueueLessDatabase) {

    fun observeAllFeedback(): Flow<List<FeedbackEntity>> =
        db.feedbackDao().observeAllFeedback()

    suspend fun submitFeedback(
        user: UserProfile,
        serviceType: String,
        rating: Int,
        comments: String
    ) {
        db.withTransaction {
            db.feedbackDao().insert(
                FeedbackEntity(
                    feedbackId = "fb_${UUID.randomUUID().toString().take(8)}",
                    userId = user.userId,
                    studentName = user.name,
                    serviceType = serviceType,
                    rating = rating.coerceIn(1, 5),
                    comments = comments.trim().ifEmpty { "No additional comments" },
                    createdAt = System.currentTimeMillis()
                )
            )
            db.userDao().addRewardPoints(user.userId, 10)
        }
    }
}
