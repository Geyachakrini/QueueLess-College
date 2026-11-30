package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.BookReservationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookReservationDao {
    @Query("SELECT * FROM book_reservations ORDER BY createdAt DESC")
    fun observeAllReservations(): Flow<List<BookReservationEntity>>

    @Query(
        "SELECT * FROM book_reservations WHERE userId = :userId AND bookId = :bookId " +
            "AND status IN ('RESERVED', 'WAITLISTED', 'ISSUED') LIMIT 1"
    )
    suspend fun findActiveForUserAndBook(userId: String, bookId: String): BookReservationEntity?

    @Query(
        "SELECT * FROM book_reservations WHERE bookId = :bookId AND status = 'WAITLISTED' " +
            "ORDER BY createdAt ASC LIMIT 1"
    )
    suspend fun findNextWaitlisted(bookId: String): BookReservationEntity?

    @Query("SELECT COALESCE(MAX(sequenceNumber), 100) FROM book_reservations")
    suspend fun getMaxSequence(): Int

    @Query("SELECT * FROM book_reservations WHERE reservationId = :reservationId LIMIT 1")
    suspend fun findById(reservationId: String): BookReservationEntity?

    @Query(
        "SELECT * FROM book_reservations WHERE qrPayload = :query " +
            "OR UPPER(reservationCode) = UPPER(:query) " +
            "OR UPPER(reservationCode) = UPPER('#' || :query) LIMIT 1"
    )
    suspend fun findByQrOrCode(query: String): BookReservationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reservation: BookReservationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(reservations: List<BookReservationEntity>)

    @Query("SELECT COUNT(*) FROM book_reservations")
    suspend fun countAll(): Int
}
