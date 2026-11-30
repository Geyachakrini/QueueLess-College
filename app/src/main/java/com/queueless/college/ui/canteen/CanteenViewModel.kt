package com.queueless.college.ui.canteen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueless.college.core.ServiceLocator
import com.queueless.college.data.local.entity.CanteenOrderEntity
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.repository.CartEntry
import com.queueless.college.data.repository.OrderOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CanteenEvent {
    data class OrderPlaced(val order: CanteenOrderEntity) : CanteenEvent
    data class Message(val text: String) : CanteenEvent
    data class VerifiedOrder(val order: CanteenOrderEntity) : CanteenEvent
}

class CanteenViewModel : ViewModel() {

    private val repo = ServiceLocator.canteenRepository

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    val menuItems: StateFlow<List<FoodItemEntity>> = repo.observeMenu()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allOrders: StateFlow<List<CanteenOrderEntity>> = repo.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _cartQuantities = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cartQuantities: StateFlow<Map<String, Int>> = _cartQuantities.asStateFlow()

    private val _events = MutableStateFlow<CanteenEvent?>(null)
    val events: StateFlow<CanteenEvent?> = _events.asStateFlow()

    fun incrementItem(item: FoodItemEntity) {
        if (!item.isAvailable) return
        val current = _cartQuantities.value.toMutableMap()
        current[item.itemId] = (current[item.itemId] ?: 0) + 1
        _cartQuantities.value = current
    }

    fun decrementItem(item: FoodItemEntity) {
        val current = _cartQuantities.value.toMutableMap()
        val qty = (current[item.itemId] ?: 0) - 1
        if (qty <= 0) current.remove(item.itemId) else current[item.itemId] = qty
        _cartQuantities.value = current
    }

    fun currentCartEntries(): List<CartEntry> {
        val qtyMap = _cartQuantities.value
        return menuItems.value.mapNotNull { item ->
            val q = qtyMap[item.itemId] ?: 0
            if (q > 0) CartEntry(item, q) else null
        }
    }

    fun placeOrder(user: UserProfile, pickupSlot: String) {
        val entries = currentCartEntries()
        viewModelScope.launch {
            when (val res = repo.placeOrder(user, entries, pickupSlot)) {
                is OrderOutcome.Success -> {
                    _cartQuantities.value = emptyMap()
                    _events.value = CanteenEvent.OrderPlaced(res.order)
                }
                is OrderOutcome.Error -> {
                    _events.value = CanteenEvent.Message(res.message)
                }
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repo.updateOrderStatus(orderId, newStatus)
            _events.value = CanteenEvent.Message("Order updated to $newStatus")
        }
    }

    fun verifyOrder(query: String) {
        viewModelScope.launch {
            val found = repo.verifyQrOrOrderNumber(query)
            if (found != null) {
                _events.value = CanteenEvent.VerifiedOrder(found)
            } else {
                _events.value = CanteenEvent.Message("No canteen order found matching \"$query\".")
            }
        }
    }

    fun clearEvent() {
        _events.value = null
    }
}
