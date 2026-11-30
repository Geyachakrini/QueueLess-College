package com.queueless.college.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueless.college.core.ServiceLocator
import com.queueless.college.data.local.entity.AdminServiceEntity
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.repository.BookingOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AdminActionEvent {
    data class TokenBooked(val token: AdminTokenEntity) : AdminActionEvent
    data class Message(val text: String) : AdminActionEvent
    data class VerifiedToken(val token: AdminTokenEntity) : AdminActionEvent
}

class AdminViewModel : ViewModel() {

    private val repo = ServiceLocator.adminServiceRepository

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    val services: StateFlow<List<AdminServiceEntity>> = repo.observeServices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allTokens: StateFlow<List<AdminTokenEntity>> = repo.observeAllTokens()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _events = MutableStateFlow<AdminActionEvent?>(null)
    val events: StateFlow<AdminActionEvent?> = _events.asStateFlow()

    fun bookToken(user: UserProfile, serviceId: String, notes: String) {
        viewModelScope.launch {
            when (val outcome = repo.bookToken(user, serviceId, notes)) {
                is BookingOutcome.Success -> {
                    _events.value = AdminActionEvent.TokenBooked(outcome.token)
                }
                is BookingOutcome.Error -> {
                    _events.value = AdminActionEvent.Message(outcome.message)
                }
            }
        }
    }

    fun callNextToken() {
        viewModelScope.launch {
            val next = repo.callNextToken()
            _events.value = if (next != null) {
                AdminActionEvent.Message("Called ${next.tokenNumber} (${next.studentName})")
            } else {
                AdminActionEvent.Message("No waiting tokens in the queue right now.")
            }
        }
    }

    fun skipToken(tokenId: String) {
        viewModelScope.launch {
            repo.skipToken(tokenId)
            _events.value = AdminActionEvent.Message("Token skipped.")
        }
    }

    fun recallToken(tokenId: String) {
        viewModelScope.launch {
            repo.recallToken(tokenId)
            _events.value = AdminActionEvent.Message("Token recalled to counter.")
        }
    }

    fun completeToken(tokenId: String) {
        viewModelScope.launch {
            repo.completeToken(tokenId)
            _events.value = AdminActionEvent.Message("Token verified and completed.")
        }
    }

    fun verifyTokenCode(rawInput: String) {
        viewModelScope.launch {
            val match = repo.verifyQrOrTokenCode(rawInput)
            if (match != null) {
                _events.value = AdminActionEvent.VerifiedToken(match)
            } else {
                _events.value = AdminActionEvent.Message("Invalid or expired token/QR code.")
            }
        }
    }

    fun setCounterOpen(serviceId: String, isOpen: Boolean) {
        viewModelScope.launch {
            repo.setCounterOpen(serviceId, isOpen)
        }
    }

    fun clearEvent() {
        _events.value = null
    }
}
