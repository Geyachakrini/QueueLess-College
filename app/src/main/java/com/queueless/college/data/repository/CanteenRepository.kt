package com.queueless.college.data.repository

import androidx.room.withTransaction
import com.queueless.college.data.local.LocalDataSeeder
import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.CanteenOrderEntity
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.data.local.entity.NotificationEntity
import com.queueless.college.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed interface OrderOutcome {
    data class Success(val order: CanteenOrderEntity) : OrderOutcome
    data class Error(val message: String) : OrderOutcome
}

data class CartEntry(
    val item: FoodItemEntity,
    val quantity: Int
)

/**
 * Shared Smart Canteen repository backed by Room transactions.
 * Synchronizes `canteen_orders`, `activities`, and `notifications` across Student & Staff.
 */
class CanteenRepository(private val db: QueueLessDatabase) {

    fun observeMenu(): Flow<List<FoodItemEntity>> =
        db.foodItemDao().observeAllItems()

    fun observeAllOrders(): Flow<List<CanteenOrderEntity>> =
        db.canteenOrderDao().observeAllOrders()

    suspend fun ensureSeeded() {
        LocalDataSeeder.ensureCanteenSeeded(db)
    }

    suspend fun placeOrder(
        user: UserProfile,
        cart: List<CartEntry>,
        pickupSlot: String
    ): OrderOutcome {
        LocalDataSeeder.ensureCanteenSeeded(db)
        if (cart.isEmpty()) {
            return OrderOutcome.Error("Your cart is empty.")
        }

        return db.withTransaction {
            for (entry in cart) {
                val latest = db.foodItemDao().getById(entry.item.itemId)
                if (latest == null || !latest.isAvailable) {
                    return@withTransaction OrderOutcome.Error(
                        "${entry.item.name} is currently sold out. Please remove it from cart."
                    )
                }
            }

            val nextSeq = db.canteenOrderDao().getMaxSequence() + 1
            val orderNumber = "#$nextSeq"
            val orderId = "ord_${UUID.randomUUID().toString().take(8)}"
            val now = System.currentTimeMillis()
            val summary = cart.joinToString(", ") { "${it.quantity}x ${it.item.name}" }
            val totalInr = cart.sumOf { it.item.priceInr * it.quantity }
            val estMins = (cart.maxOfOrNull { it.item.prepMinutes } ?: 6) + 2
            val qrPayload = "QLC:ORDER:$nextSeq:${user.userId}"

            val order = CanteenOrderEntity(
                orderId = orderId,
                orderNumber = orderNumber,
                sequenceNumber = nextSeq,
                userId = user.userId,
                studentName = user.name,
                studentId = user.studentId,
                itemsSummary = summary,
                totalAmountInr = totalInr,
                paymentMode = "Pay at Counter",
                pickupSlot = pickupSlot,
                orderStatus = "PLACED",
                estimatedMinutes = estMins,
                qrPayload = qrPayload,
                createdAt = now,
                updatedAt = now
            )
            db.canteenOrderDao().upsert(order)

            db.activityDao().upsert(
                ActivityItemEntity(
                    activityId = "act_ord_$orderId",
                    userId = user.userId,
                    module = "CANTEEN",
                    title = summary,
                    referenceCode = "Order $orderNumber",
                    status = "WAITING",
                    subtitle = "Main Canteen • $pickupSlot • Pay at Counter (₹$totalInr)",
                    estimatedMinutes = estMins,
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
                        title = "Canteen Order $orderNumber Placed",
                        message = "$summary (₹$totalInr) • Pickup: $pickupSlot.",
                        module = "CANTEEN",
                        isRead = false,
                        createdAt = now
                    )
                )
            )

            OrderOutcome.Success(order)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        db.withTransaction {
            val order = db.canteenOrderDao().findById(orderId) ?: return@withTransaction
            val now = System.currentTimeMillis()
            val updated = order.copy(orderStatus = newStatus, updatedAt = now)
            db.canteenOrderDao().upsert(updated)
            if (newStatus == "COLLECTED") {
                db.userDao().addRewardPoints(order.userId, 10)
            }

            val activityStatus = when (newStatus) {
                "ACCEPTED", "PREPARING" -> "PREPARING"
                "READY" -> "READY"
                "COLLECTED" -> "COMPLETED"
                "REJECTED", "CANCELLED" -> "CANCELLED"
                else -> "WAITING"
            }
            val notifMsg = when (newStatus) {
                "ACCEPTED" -> "Canteen accepted Order ${order.orderNumber}. Preparation starting soon."
                "PREPARING" -> "Your ${order.itemsSummary} is now being prepared (~${order.estimatedMinutes}m)."
                "READY" -> "Order ${order.orderNumber} is READY for collection! Show your QR pass at pickup."
                "COLLECTED" -> "Order ${order.orderNumber} verified and collected (+10 Campus Points)!"
                "REJECTED" -> "Order ${order.orderNumber} could not be fulfilled. Please check with counter."
                else -> "Order ${order.orderNumber} status: $newStatus"
            }

            db.activityDao().upsert(
                ActivityItemEntity(
                    activityId = "act_ord_${order.orderId}",
                    userId = order.userId,
                    module = "CANTEEN",
                    title = order.itemsSummary,
                    referenceCode = "Order ${order.orderNumber}",
                    status = activityStatus,
                    subtitle = "Main Canteen • ${order.pickupSlot} • Pay at Counter (₹${order.totalAmountInr})",
                    estimatedMinutes = if (newStatus == "READY" || newStatus == "COLLECTED") 0 else order.estimatedMinutes,
                    qrPayload = order.qrPayload,
                    createdAt = order.createdAt,
                    updatedAt = now
                )
            )

            db.notificationDao().insertAll(
                listOf(
                    NotificationEntity(
                        notificationId = "noti_${UUID.randomUUID().toString().take(8)}",
                        userId = order.userId,
                        title = "Order ${order.orderNumber} • $newStatus",
                        message = notifMsg,
                        module = "CANTEEN",
                        isRead = false,
                        createdAt = now
                    )
                )
            )
        }
    }

    suspend fun verifyQrOrOrderNumber(query: String): CanteenOrderEntity? =
        db.canteenOrderDao().findByQrOrOrderNumber(query.trim())

    suspend fun setItemAvailability(itemId: String, isAvailable: Boolean) {
        db.foodItemDao().setAvailable(itemId, isAvailable)
    }
}
