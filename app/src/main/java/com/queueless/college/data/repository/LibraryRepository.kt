package com.queueless.college.data.repository

import androidx.room.withTransaction
import com.queueless.college.data.local.LocalDataSeeder
import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.data.local.entity.BookReservationEntity
import com.queueless.college.data.local.entity.NotificationEntity
import com.queueless.college.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface LibraryOutcome {
    data class Success(val reservation: BookReservationEntity, val isWaitlisted: Boolean) : LibraryOutcome
    data class Error(val message: String) : LibraryOutcome
}

/**
 * Shared Digital Library repository backed by Room transactions.
 * Handles book reservation, waitlists, staff issue/return, and automatic waitlist promotion.
 */
class LibraryRepository(private val db: QueueLessDatabase) {

    fun observeBooks(): Flow<List<BookEntity>> =
        db.bookDao().observeAllBooks()

    fun observeReservations(): Flow<List<BookReservationEntity>> =
        db.bookReservationDao().observeAllReservations()

    suspend fun ensureSeeded() {
        LocalDataSeeder.ensureLibrarySeeded(db)
    }

    suspend fun reserveOrJoinWaitlist(user: UserProfile, bookId: String): LibraryOutcome {
        LocalDataSeeder.ensureLibrarySeeded(db)
        return db.withTransaction {
            val book = db.bookDao().findById(bookId)
                ?: return@withTransaction LibraryOutcome.Error("Book not found.")

            val existing = db.bookReservationDao().findActiveForUserAndBook(user.userId, bookId)
            if (existing != null) {
                return@withTransaction LibraryOutcome.Error(
                    "You already have an active ${existing.status.lowercase()} entry (${existing.reservationCode}) for this book."
                )
            }

            val nextSeq = db.bookReservationDao().getMaxSequence() + 1
            val code = "#LIB-$nextSeq"
            val resId = "res_${UUID.randomUUID().toString().take(8)}"
            val now = System.currentTimeMillis()
            val qrPayload = "QLC:LIB:$nextSeq:${user.userId}"
            val isWaitlisted = book.availableCopies <= 0
            val status = if (isWaitlisted) "WAITLISTED" else "RESERVED"

            if (!isWaitlisted) {
                db.bookDao().upsert(book.copy(availableCopies = book.availableCopies - 1))
            }

            val reservation = BookReservationEntity(
                reservationId = resId,
                reservationCode = code,
                sequenceNumber = nextSeq,
                bookId = book.bookId,
                bookTitle = book.title,
                shelfLocation = book.shelfLocation,
                userId = user.userId,
                studentName = user.name,
                studentId = user.studentId,
                status = status,
                dueDateText = if (isWaitlisted) "In waitlist queue" else "Collect within 24h",
                qrPayload = qrPayload,
                createdAt = now,
                updatedAt = now
            )
            db.bookReservationDao().upsert(reservation)

            val activityStatus = if (isWaitlisted) "WAITING" else "READY"
            val subtitle = if (isWaitlisted) {
                "Waitlisted • Currently all copies issued"
            } else {
                "Central Library • ${book.shelfLocation} • Collect at Desk 2"
            }
            db.activityDao().upsert(
                ActivityItemEntity(
                    activityId = "act_lib_$resId",
                    userId = user.userId,
                    module = "LIBRARY",
                    title = book.title,
                    referenceCode = "Res $code",
                    status = activityStatus,
                    subtitle = subtitle,
                    estimatedMinutes = 0,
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
                        title = if (isWaitlisted) "Joined Waitlist $code" else "Book Reserved ($code)",
                        message = if (isWaitlisted) {
                            "Added to waitlist for ${book.title}. You'll be notified when a copy returns."
                        } else {
                            "${book.title} reserved at ${book.shelfLocation}. Show your QR pass at Library Desk 2."
                        },
                        module = "LIBRARY",
                        isRead = false,
                        createdAt = now
                    )
                )
            )

            LibraryOutcome.Success(reservation, isWaitlisted)
        }
    }

    suspend fun verifyQrOrCode(query: String): BookReservationEntity? =
        db.bookReservationDao().findByQrOrCode(query.trim())

    suspend fun addBook(
        title: String,
        author: String,
        subject: String,
        shelfLocation: String,
        copies: Int
    ) {
        val id = "bk_${UUID.randomUUID().toString().take(8)}"
        db.bookDao().upsert(
            BookEntity(
                bookId = id,
                title = title.trim(),
                author = author.trim(),
                subject = subject.trim(),
                description = "Added by Campus Admin",
                shelfLocation = shelfLocation.trim(),
                totalCopies = copies.coerceAtLeast(1),
                availableCopies = copies.coerceAtLeast(1)
            )
        )
    }

    private suspend fun promoteNextWaitlistedIfAny(bookId: String, now: Long): Boolean {
        val nextWaiter = db.bookReservationDao().findNextWaitlisted(bookId) ?: return false
        val promoted = nextWaiter.copy(
            status = "RESERVED",
            dueDateText = "Collect within 24h",
            updatedAt = now
        )
        db.bookReservationDao().upsert(promoted)
        db.activityDao().upsert(
            ActivityItemEntity(
                activityId = "act_lib_${promoted.reservationId}",
                userId = promoted.userId,
                module = "LIBRARY",
                title = promoted.bookTitle,
                referenceCode = "Res ${promoted.reservationCode}",
                status = "READY",
                subtitle = "Promoted from waitlist! Collect at Desk 2 (${promoted.shelfLocation})",
                estimatedMinutes = 0,
                qrPayload = promoted.qrPayload,
                createdAt = promoted.createdAt,
                updatedAt = now
            )
        )
        db.notificationDao().insertAll(
            listOf(
                NotificationEntity(
                    notificationId = "noti_${UUID.randomUUID().toString().take(8)}",
                    userId = promoted.userId,
                    title = "Waitlisted Book Available!",
                    message = "${promoted.bookTitle} (${promoted.reservationCode}) is now ready for collection at Desk 2.",
                    module = "LIBRARY",
                    isRead = false,
                    createdAt = now
                )
            )
        )
        return true
    }

    suspend fun setBookAvailableCopies(bookId: String, availableCopies: Int) {
        db.withTransaction {
            val book = db.bookDao().findById(bookId) ?: return@withTransaction
            val target = availableCopies.coerceIn(0, book.totalCopies)
            val added = target - book.availableCopies
            if (added <= 0) {
                db.bookDao().upsert(book.copy(availableCopies = target))
                return@withTransaction
            }
            var remainingShelfCopies = book.availableCopies
            val now = System.currentTimeMillis()
            repeat(added) {
                if (!promoteNextWaitlistedIfAny(bookId, now)) {
                    remainingShelfCopies = (remainingShelfCopies + 1).coerceAtMost(book.totalCopies)
                }
            }
            db.bookDao().upsert(book.copy(availableCopies = remainingShelfCopies))
        }
    }

    suspend fun issueBook(reservationId: String) {
        db.withTransaction {
            val res = db.bookReservationDao().findById(reservationId) ?: return@withTransaction
            if (res.status != "RESERVED") return@withTransaction
            val now = System.currentTimeMillis()
            val dueMillis = now + 14L * 24 * 60 * 60 * 1000
            val dueText = "Due " + SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(dueMillis))
            val updated = res.copy(status = "ISSUED", dueDateText = dueText, updatedAt = now)
            db.bookReservationDao().upsert(updated)
            db.userDao().addRewardPoints(res.userId, 10)

            db.activityDao().upsert(
                ActivityItemEntity(
                    activityId = "act_lib_${res.reservationId}",
                    userId = res.userId,
                    module = "LIBRARY",
                    title = res.bookTitle,
                    referenceCode = "Res ${res.reservationCode}",
                    status = "COMPLETED",
                    subtitle = "Issued • $dueText • ${res.shelfLocation}",
                    estimatedMinutes = 0,
                    qrPayload = res.qrPayload,
                    createdAt = res.createdAt,
                    updatedAt = now
                )
            )
            db.notificationDao().insertAll(
                listOf(
                    NotificationEntity(
                        notificationId = "noti_${UUID.randomUUID().toString().take(8)}",
                        userId = res.userId,
                        title = "Book Issued (${res.reservationCode})",
                        message = "${res.bookTitle} issued. Return reminder: $dueText.",
                        module = "LIBRARY",
                        isRead = false,
                        createdAt = now
                    )
                )
            )
        }
    }

    suspend fun returnBook(reservationId: String) {
        db.withTransaction {
            val res = db.bookReservationDao().findById(reservationId) ?: return@withTransaction
            if (res.status != "ISSUED") return@withTransaction
            val now = System.currentTimeMillis()
            db.bookReservationDao().upsert(
                res.copy(status = "RETURNED", dueDateText = "Returned", updatedAt = now)
            )

            val book = db.bookDao().findById(res.bookId) ?: return@withTransaction
            if (!promoteNextWaitlistedIfAny(book.bookId, now)) {
                val newCopies = (book.availableCopies + 1).coerceAtMost(book.totalCopies)
                db.bookDao().upsert(book.copy(availableCopies = newCopies))
            }
        }
    }
}
