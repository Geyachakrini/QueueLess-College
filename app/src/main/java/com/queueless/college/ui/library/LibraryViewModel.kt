package com.queueless.college.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueless.college.core.ServiceLocator
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.data.local.entity.BookReservationEntity
import com.queueless.college.data.model.UserProfile
import com.queueless.college.data.repository.LibraryOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LibraryEvent {
    data class Message(val text: String) : LibraryEvent
    data class VerifiedReservation(val reservation: BookReservationEntity) : LibraryEvent
}

class LibraryViewModel : ViewModel() {

    private val repo = ServiceLocator.libraryRepository

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    val books: StateFlow<List<BookEntity>> = repo.observeBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reservations: StateFlow<List<BookReservationEntity>> = repo.observeReservations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _events = MutableStateFlow<LibraryEvent?>(null)
    val events: StateFlow<LibraryEvent?> = _events.asStateFlow()

    fun reserveOrWaitlist(user: UserProfile, bookId: String) {
        viewModelScope.launch {
            when (val res = repo.reserveOrJoinWaitlist(user, bookId)) {
                is LibraryOutcome.Success -> {
                    val msg = if (res.isWaitlisted) {
                        "Joined waitlist (${res.reservation.reservationCode})!"
                    } else {
                        "Book reserved (${res.reservation.reservationCode})! Show QR Pass at Desk 2."
                    }
                    _events.value = LibraryEvent.Message(msg)
                }
                is LibraryOutcome.Error -> {
                    _events.value = LibraryEvent.Message(res.message)
                }
            }
        }
    }

    fun issueBook(reservationId: String) {
        viewModelScope.launch {
            repo.issueBook(reservationId)
            _events.value = LibraryEvent.Message("Book issued! 14-day return reminder sent.")
        }
    }

    fun returnBook(reservationId: String) {
        viewModelScope.launch {
            repo.returnBook(reservationId)
            _events.value = LibraryEvent.Message("Book returned & waitlist checked.")
        }
    }

    fun verifyReservation(query: String) {
        viewModelScope.launch {
            val found = repo.verifyQrOrCode(query)
            if (found != null) {
                _events.value = LibraryEvent.VerifiedReservation(found)
            } else {
                _events.value = LibraryEvent.Message("No library reservation found matching \"$query\".")
            }
        }
    }

    fun setBookAvailableCopies(bookId: String, availableCopies: Int) {
        viewModelScope.launch {
            repo.setBookAvailableCopies(bookId, availableCopies)
            _events.value = LibraryEvent.Message("Updated available copies.")
        }
    }

    fun addBook(title: String, author: String, subject: String, shelfLocation: String, copies: Int) {
        viewModelScope.launch {
            repo.addBook(title, author, subject, shelfLocation, copies)
            _events.value = LibraryEvent.Message("Added \"$title\" to library catalogue.")
        }
    }

    fun clearEvent() {
        _events.value = null
    }
}
