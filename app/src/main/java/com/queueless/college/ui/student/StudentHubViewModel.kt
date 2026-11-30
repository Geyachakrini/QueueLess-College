package com.queueless.college.ui.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueless.college.core.ServiceLocator
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.NotificationEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CampusPulseUi(
    val adminWaitText: String = "0m",
    val adminLoadLabel: String = "Quiet",
    val canteenWaitText: String = "0m",
    val canteenLoadLabel: String = "Quiet",
    val libraryAvailText: String = "0 avail",
    val libraryLoadLabel: String = "Ready"
)

@OptIn(ExperimentalCoroutinesApi::class)
class StudentHubViewModel : ViewModel() {

    private val db = ServiceLocator.database
    private val hubRepo = ServiceLocator.studentHubRepository
    private val activeUserId = MutableStateFlow<String?>(null)

    fun bindUser(userId: String) {
        if (activeUserId.value != userId) {
            activeUserId.value = userId
        }
    }

    val rewardPoints: StateFlow<Int> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(0)
            else db.userDao().observeById(uid).map { it?.rewardPoints ?: 0 }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val campusPulse: StateFlow<CampusPulseUi> = combine(
        db.adminTokenDao().observeAllTokens(),
        db.canteenOrderDao().observeAllOrders(),
        db.bookDao().observeAllBooks()
    ) { tokens, orders, books ->
        val waitingTokens = tokens.count { it.tokenStatus == "WAITING" }
        val adminMins = waitingTokens * 4
        val adminLabel = when {
            waitingTokens == 0 -> "No queue"
            waitingTokens <= 3 -> "Moderate"
            else -> "Busy ($waitingTokens)"
        }

        val activeOrders = orders.count { it.orderStatus in setOf("PLACED", "ACCEPTED", "PREPARING") }
        val canteenMins = if (activeOrders == 0) 3 else activeOrders * 5
        val canteenLabel = when {
            activeOrders <= 1 -> "Normal"
            activeOrders <= 3 -> "Active ($activeOrders)"
            else -> "Peak ($activeOrders)"
        }

        val availCopies = books.sumOf { it.availableCopies }
        val libLabel = if (availCopies > 0) "Desk open" else "Waitlist only"

        CampusPulseUi(
            adminWaitText = "~${adminMins}m",
            adminLoadLabel = adminLabel,
            canteenWaitText = "~${canteenMins}m",
            canteenLoadLabel = canteenLabel,
            libraryAvailText = "$availCopies copies",
            libraryLoadLabel = libLabel
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CampusPulseUi())

    val activeActivities: StateFlow<List<ActivityItemEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else hubRepo.observeActiveActivities(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allActivities: StateFlow<List<ActivityItemEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else hubRepo.observeAllActivities(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else hubRepo.observeNotifications(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(0) else hubRepo.observeUnreadCount(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun cancelActivity(activityId: String) {
        viewModelScope.launch {
            hubRepo.cancelActivity(activityId)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            hubRepo.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            hubRepo.markAllNotificationsRead(uid)
        }
    }

    fun createQuickBooking(
        module: String,
        title: String,
        referenceCode: String,
        status: String,
        subtitle: String,
        estimatedMinutes: Int
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            hubRepo.createQuickActivity(
                userId = uid,
                module = module,
                title = title,
                referenceCode = referenceCode,
                status = status,
                subtitle = subtitle,
                estimatedMinutes = estimatedMinutes
            )
        }
    }
}
