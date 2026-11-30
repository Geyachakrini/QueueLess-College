package com.queueless.college.core

import android.content.Context
import com.google.firebase.FirebaseApp
import com.queueless.college.data.local.QueueLessDatabase
import com.queueless.college.data.repository.AdminServiceRepository
import com.queueless.college.data.repository.AuthRepository
import com.queueless.college.data.repository.CanteenRepository
import com.queueless.college.data.repository.FeedbackRepository
import com.queueless.college.data.repository.FirebaseAuthRepository
import com.queueless.college.data.repository.LibraryRepository
import com.queueless.college.data.repository.RoomAuthRepository
import com.queueless.college.data.repository.StudentHubRepository

/**
 * Central dependency provider.
 * Uses RoomAuthRepository + StudentHubRepository + AdminServiceRepository by default
 * for zero-setup offline-first persistence across Student, Staff, and Admin roles.
 */
object ServiceLocator {

    @Volatile
    private var appContext: Context? = null

    val preferences: AppPreferences by lazy {
        val ctx = checkNotNull(appContext) { "ServiceLocator.init(context) must be called first." }
        AppPreferences(ctx)
    }

    val database: QueueLessDatabase by lazy {
        val ctx = checkNotNull(appContext) { "ServiceLocator.init(context) must be called first." }
        QueueLessDatabase.getInstance(ctx)
    }

    val authRepository: AuthRepository by lazy {
        val ctx = checkNotNull(appContext) { "ServiceLocator.init(context) must be called first." }
        val firebaseInitialized = FirebaseApp.getApps(ctx).isNotEmpty()
        if (firebaseInitialized) {
            FirebaseAuthRepository()
        } else {
            RoomAuthRepository(database, preferences)
        }
    }

    val studentHubRepository: StudentHubRepository by lazy {
        StudentHubRepository(database)
    }

    val adminServiceRepository: AdminServiceRepository by lazy {
        AdminServiceRepository(database)
    }

    val canteenRepository: CanteenRepository by lazy {
        CanteenRepository(database)
    }

    val libraryRepository: LibraryRepository by lazy {
        LibraryRepository(database)
    }

    val feedbackRepository: FeedbackRepository by lazy {
        FeedbackRepository(database)
    }

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }
}
