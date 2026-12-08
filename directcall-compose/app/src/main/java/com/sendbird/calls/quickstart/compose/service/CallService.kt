package com.sendbird.calls.quickstart.compose.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.sendbird.calls.quickstart.compose.MainActivity
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.calls.DirectCallPhase
import com.sendbird.calls.quickstart.compose.calls.DirectCallState
import com.sendbird.calls.quickstart.compose.calls.TAG
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * A foreground service that keeps the call in [CallsManager.activeSession] running while the app is in
 * the background, and shows its notification:
 * - ringing: an incoming call notification with Decline / Accept, which opens the call screen over the lock screen
 * - dialing or connected: an ongoing call notification with End
 *
 * The service stops itself when the call ends.
 */
class CallService : Service() {
    private val scope = MainScope()

    /** Whether startForeground() has been called since the service was started. */
    private var hasStartedForeground = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        scope.launch {
            CallsManager.activeSession.collectLatest { session ->
                if (session == null) {
                    stop()
                    return@collectLatest
                }
                session.state.collect { state ->
                    if (state.phase == DirectCallPhase.ENDED) stop() else startForeground(state, session.callId)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val session = CallsManager.activeSession.value
        if (intent?.action == ACTION_END) session?.end()

        // A service started with startForegroundService() must call startForeground() right away.
        // stop() also calls it when the call has already ended.
        if (session != null) {
            startForeground(session.state.value, session.callId)
        } else {
            stop()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startForeground(state: DirectCallState, callId: String?) {
        // [Calls] Add the microphone type only once the call is connected. While an incoming call is ringing,
        // the app may still be in the background, and Android 14 or higher does not allow the microphone
        // type from the background.
        val type = if (state.phase == DirectCallPhase.CONNECTED) {
            PHONE_CALL_TYPE or MICROPHONE_TYPE
        } else {
            PHONE_CALL_TYPE
        }
        startForeground(buildNotification(state, callId), type)
    }

    private fun startForeground(notification: Notification, type: Int) {
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
            hasStartedForeground = true
        } catch (e: Exception) {
            // For example, a call that rings through the SDK's connection while the app is in the background
            // cannot start a foreground service on Android 12 or higher. Push notifications are allowed to.
            Log.w(TAG, "startForeground() failed: ${e.message}")
        }
    }

    private fun stop() {
        // A service started with startForegroundService() must call startForeground() even when the call has
        // already ended, or the system ends the app. Show a plain notification for that, removed right away.
        if (!hasStartedForeground) startForeground(buildStoppingNotification(), PHONE_CALL_TYPE)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /**
     * The call notification, in the same layout as the directcall-kotlin sample: the remote user as the title,
     * "Voice call from Sendbird Calls" as the text, and
     * - ringing: Decline and Accept buttons, and a full-screen intent that opens the call screen over the lock screen
     * - dialing or connected: an End button, and tapping the notification opens the call screen
     */
    private fun buildNotification(state: DirectCallState, callId: String?): Notification {
        val openCall = activityIntent(callId, accept = false, requestCode = REQUEST_OPEN)
        val end = PendingIntent.getService(
            this,
            REQUEST_END,
            Intent(this, CallService::class.java).setAction(ACTION_END),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val isRinging = state.phase == DirectCallPhase.RINGING
        // Ring loudly unless the user is already looking at the app (which shows the call screen itself).
        val isAppVisible = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        val channel = if (isRinging && !isAppVisible) CHANNEL_INCOMING else CHANNEL_ONGOING

        return NotificationCompat.Builder(this, channel)
            .setContentTitle(state.remoteDisplayName)
            .setContentText(contentText(state))
            .setSmallIcon(R.drawable.ic_sendbird)
            .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.icon_push_oreo))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .apply {
                if (isRinging) {
                    addAction(0, getString(R.string.calls_decline), end)
                    addAction(0, getString(R.string.calls_accept), activityIntent(callId, accept = true, requestCode = REQUEST_ACCEPT))
                    // Opens the call screen over the lock screen. While the device is in use,
                    // the system shows the notification as a heads-up notification instead.
                    setFullScreenIntent(openCall, true)
                } else {
                    setContentIntent(openCall)
                    addAction(0, getString(R.string.calls_end), end)
                }
            }
            .build()
    }

    /** The notification for a service that stops before it has shown a call, e.g. because the call has already ended. */
    private fun buildStoppingNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ONGOING)
            .setContentTitle(getString(R.string.calls_app_name))
            .setSmallIcon(R.drawable.ic_sendbird)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .build()

    /** "Voice call from Sendbird Calls", the same text as the directcall-kotlin sample. */
    private fun contentText(state: DirectCallState): String = getString(
        if (state.isVideoCall) R.string.calls_notification_video_calling_content else R.string.calls_notification_voice_calling_content,
        getString(R.string.calls_app_name),
    )

    private fun activityIntent(callId: String?, accept: Boolean, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(
            this,
            requestCode,
            MainActivity.callIntent(this, callId, accept),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_INCOMING, getString(R.string.notification_channel_incoming), NotificationManager.IMPORTANCE_HIGH)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ONGOING, getString(R.string.notification_channel_ongoing), NotificationManager.IMPORTANCE_LOW)
        )
    }

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_INCOMING = "incoming_calls"
        private const val CHANNEL_ONGOING = "ongoing_calls"
        private const val ACTION_END = "com.sendbird.calls.quickstart.compose.action.END_CALL"
        private const val REQUEST_OPEN = 1
        private const val REQUEST_ACCEPT = 2
        private const val REQUEST_END = 3

        private val PHONE_CALL_TYPE =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL else 0
        private val MICROPHONE_TYPE =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0

        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, CallService::class.java))
            } catch (e: Exception) {
                Log.w(TAG, "Could not start CallService: ${e.message}")
            }
        }
    }
}
