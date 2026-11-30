package com.queueless.college.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.queueless.college.data.local.dao.ActivityDao
import com.queueless.college.data.local.dao.AdminServiceDao
import com.queueless.college.data.local.dao.AdminTokenDao
import com.queueless.college.data.local.dao.BookDao
import com.queueless.college.data.local.dao.BookReservationDao
import com.queueless.college.data.local.dao.CanteenOrderDao
import com.queueless.college.data.local.dao.FeedbackDao
import com.queueless.college.data.local.dao.FoodItemDao
import com.queueless.college.data.local.dao.NotificationDao
import com.queueless.college.data.local.dao.UserDao
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.AdminServiceEntity
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.data.local.entity.BookReservationEntity
import com.queueless.college.data.local.entity.CanteenOrderEntity
import com.queueless.college.data.local.entity.FeedbackEntity
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.data.local.entity.NotificationEntity
import com.queueless.college.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ActivityItemEntity::class,
        NotificationEntity::class,
        AdminServiceEntity::class,
        AdminTokenEntity::class,
        FoodItemEntity::class,
        CanteenOrderEntity::class,
        BookEntity::class,
        BookReservationEntity::class,
        FeedbackEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class QueueLessDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun activityDao(): ActivityDao
    abstract fun notificationDao(): NotificationDao
    abstract fun adminServiceDao(): AdminServiceDao
    abstract fun adminTokenDao(): AdminTokenDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun canteenOrderDao(): CanteenOrderDao
    abstract fun bookDao(): BookDao
    abstract fun bookReservationDao(): BookReservationDao
    abstract fun feedbackDao(): FeedbackDao

    companion object {
        @Volatile
        private var instance: QueueLessDatabase? = null

        fun getInstance(context: Context): QueueLessDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QueueLessDatabase::class.java,
                    "queueless_college.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
