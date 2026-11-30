package com.queueless.college.core

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight local preferences for onboarding state, active session, and theme mode.
 */
class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("queueless_prefs", Context.MODE_PRIVATE)

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()

    var activeUserId: String?
        get() = prefs.getString(KEY_ACTIVE_USER_ID, null)
        set(value) = prefs.edit().putString(KEY_ACTIVE_USER_ID, value).apply()

    var isDarkModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    // 0 means no upcoming class set; >0 means minutes until next lecture
    var nextClassInMinutes: Int
        get() = prefs.getInt(KEY_NEXT_CLASS_MINS, 0)
        set(value) = prefs.edit().putInt(KEY_NEXT_CLASS_MINS, value).apply()

    // Retained for backward compatibility with DemoAuthRepository if needed
    var demoRole: String?
        get() = prefs.getString(KEY_DEMO_ROLE, null)
        set(value) = prefs.edit().putString(KEY_DEMO_ROLE, value).apply()

    fun clearSession() {
        prefs.edit().remove(KEY_ACTIVE_USER_ID).remove(KEY_DEMO_ROLE).apply()
    }

    fun clearDemoSession() = clearSession()

    private companion object {
        const val KEY_ONBOARDING_DONE = "onboarding_done"
        const val KEY_ACTIVE_USER_ID = "active_user_id"
        const val KEY_DARK_MODE = "dark_mode_enabled"
        const val KEY_NEXT_CLASS_MINS = "next_class_mins"
        const val KEY_DEMO_ROLE = "demo_role"
    }
}
