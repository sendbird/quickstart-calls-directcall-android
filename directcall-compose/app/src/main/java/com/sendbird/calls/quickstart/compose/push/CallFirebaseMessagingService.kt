package com.sendbird.calls.quickstart.compose.push

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sendbird.calls.SendBirdCall
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.calls.TAG
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * Receives FCM messages. An incoming call push wakes up the app even when it is not running,
 * and the SDK turns it into `SendBirdCallListener.onRinging()` (see [CallsManager.init]).
 */
class CallFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        if (!CallsManager.isInitialized) return // No user has signed in on this device yet.
        // [Calls] Hand the push to the SDK. It returns false if the message is not from Sendbird Calls.
        val handled = SendBirdCall.handleFirebaseMessageData(message.data)
        Log.i(TAG, "onMessageReceived() => handled by Calls SDK: $handled")
    }

    // Deprecated together with FirebaseMessaging.getToken(). See CallsManager.fetchFcmToken().
    @Suppress("OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        // FCM issued a new token: register it again for the signed-in user.
        if (CallsManager.currentUser == null) return
        MainScope().launch {
            // registerPushToken() saves the token once it is registered.
            runCatching { CallsManager.registerPushToken(token) }
                .onFailure { Log.w(TAG, "registerPushToken() failed: ${it.message}") }
        }
    }
}
