package com.sendbird.calls.quickstart.compose.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Keeps the sign-in information so that the app can sign in again automatically on the next launch.
 *
 * The access token is never saved on the device. In production, your app must get the token of the signed-in user
 * from your own server, which issues it with the Platform API.
 */
object PrefStore {
    private const val PREF_NAME = "sendbird_calls_compose"
    private const val KEY_APP_ID = "app_id"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_CALLEE_ID = "callee_id"
    private const val KEY_PUSH_TOKEN = "push_token"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        // Remove the access token that an earlier version of this sample saved.
        prefs.edit { remove(KEY_ACCESS_TOKEN) }
    }

    var appId: String?
        get() = prefs.getString(KEY_APP_ID, null)
        set(value) = prefs.edit { putString(KEY_APP_ID, value) }

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) = prefs.edit { putString(KEY_USER_ID, value) }

    /** The last user ID that was called, to fill in the dial screen. */
    var calleeId: String?
        get() = prefs.getString(KEY_CALLEE_ID, null)
        set(value) = prefs.edit { putString(KEY_CALLEE_ID, value) }

    /** The FCM token registered for the signed-in user. Needed to unregister it on sign out. */
    var pushToken: String?
        get() = prefs.getString(KEY_PUSH_TOKEN, null)
        set(value) = prefs.edit { putString(KEY_PUSH_TOKEN, value) }

    fun clearUser() {
        prefs.edit {
            remove(KEY_USER_ID)
            remove(KEY_CALLEE_ID)
        }
    }
}
