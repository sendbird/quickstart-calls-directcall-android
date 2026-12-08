package com.sendbird.calls.quickstart.compose.calls

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.sendbird.calls.AcceptParams
import com.sendbird.calls.AuthenticateParams
import com.sendbird.calls.CallOptions
import com.sendbird.calls.DialParams
import com.sendbird.calls.DirectCall
import com.sendbird.calls.DirectCallLog
import com.sendbird.calls.internal.PushTokenType
import com.sendbird.calls.RoomInvitation
import com.sendbird.calls.SendBirdCall
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.User
import com.sendbird.calls.handler.CompletionHandler
import com.sendbird.calls.handler.SendBirdCallListener
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.data.PrefStore
import com.sendbird.calls.quickstart.compose.service.CallService
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

const val TAG = "CallsCompose"

/** A request to show the call screen, e.g. for an incoming call or from a notification. */
data class CallScreenRequest(val callId: String)

/**
 * The single place where the app talks to the Sendbird Calls SDK ([SendBirdCall]) for
 * initialization, authentication, push notifications and starting calls.
 * Controls of an ongoing call live in [DirectCallSession].
 *
 * The ongoing call is kept here ([activeSession]) rather than in a screen, so that it continues
 * while the app is in the background. [CallService] shows its notification.
 *
 * Every SDK call is marked with `// [Calls]`.
 */
object CallsManager {
    private const val LISTENER_ID = "CallsManager"

    private val scope = MainScope()
    private lateinit var appContext: Context

    /** Whether [init] has succeeded. Most SDK APIs throw if they are used before `SendBirdCall.init()`. */
    var isInitialized: Boolean = false
        private set

    private val _isAuthenticated = MutableStateFlow(false)

    /** Whether a user is signed in. */
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _activeSession = MutableStateFlow<DirectCallSession?>(null)

    /** The call in progress (dialing, ringing or connected), or `null`. This sample handles one call at a time. */
    val activeSession: StateFlow<DirectCallSession?> = _activeSession.asStateFlow()

    private val _callScreenRequest = MutableStateFlow<CallScreenRequest?>(null)

    /** A call that should be shown on screen. The UI shows it and then calls [consumeCallScreenRequest]. */
    val callScreenRequest: StateFlow<CallScreenRequest?> = _callScreenRequest.asStateFlow()

    private val _acceptRequest = MutableStateFlow<String?>(null)

    /**
     * The ID of a call that the user answered with Accept in the notification. The call screen answers it,
     * also when it is already showing that call, and then calls [consumeAcceptRequest].
     */
    val acceptRequest: StateFlow<String?> = _acceptRequest.asStateFlow()

    private val _endedCallLogs = MutableSharedFlow<DirectCallLog>(extraBufferCapacity = 8)

    /** The log of each call that ends, to update the call history. */
    val endedCallLogs: SharedFlow<DirectCallLog> = _endedCallLogs.asSharedFlow()

    /** The signed-in user, or `null` if no user is signed in. */
    val currentUser: User?
        get() = if (isInitialized) SendBirdCall.currentUser else null // [Calls]

    /** The application ID the SDK was initialized with. */
    val applicationId: String
        get() = SendBirdCall.applicationId // [Calls]

    val sdkVersion: String
        get() = SendBirdCall.getSdkVersion() // [Calls]

    /**
     * Initializes the SDK with a Sendbird application ID and starts listening for incoming calls.
     * Returns `false` if the SDK could not be initialized.
     */
    fun init(context: Context, appId: String): Boolean {
        appContext = context.applicationContext
        // [Calls] Initialize the SDK. Calling it again with another application ID switches the application.
        if (!SendBirdCall.init(appContext, appId)) {
            Log.e(TAG, "SendBirdCall.init() failed (appId: $appId)")
            return false
        }
        isInitialized = true

        // [Calls] onRinging() is called when someone calls the signed-in user: through the SDK's connection
        // while the app is running, or through a push notification (see CallFirebaseMessagingService).
        SendBirdCall.removeListener(LISTENER_ID)
        SendBirdCall.addListener(LISTENER_ID, object : SendBirdCallListener() {
            override fun onRinging(call: DirectCall) {
                Log.i(TAG, "onRinging(callId: ${call.callId})")
                // Allow only one call at a time: end the new call if another one is in progress.
                if (SendBirdCall.ongoingCallCount > 1 || _activeSession.value != null) {
                    call.end()
                    return
                }
                val callId = call.callId ?: return
                setActiveSession(DirectCallSession(call, DirectCallPhase.RINGING))
                _callScreenRequest.value = CallScreenRequest(callId)
            }

            override fun onInvitationReceived(invitation: RoomInvitation) {
                // Group call (room) invitations are not used in this sample.
            }
        })

        // [Calls] Sounds that the SDK plays while a direct call is dialing, ringing or reconnecting.
        SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.DIALING, R.raw.dialing)
        SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.RINGING, R.raw.ringing)
        SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.RECONNECTING, R.raw.reconnecting)
        SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.RECONNECTED, R.raw.reconnected)
        return true
    }

    /** Asks the UI to show [callId], optionally answering it. Used by notification actions. */
    fun requestCallScreen(callId: String, accept: Boolean) {
        if (accept) _acceptRequest.value = callId
        _callScreenRequest.value = CallScreenRequest(callId)
    }

    /** Clears [callScreenRequest] after the call screen has been shown. */
    fun consumeCallScreenRequest(request: CallScreenRequest) {
        _callScreenRequest.compareAndSet(request, null)
    }

    /** Clears [acceptRequest] after the call screen has answered [callId]. */
    fun consumeAcceptRequest(callId: String) {
        _acceptRequest.compareAndSet(callId, null)
    }

    /**
     * Ends the incoming call that is waiting for the user to be signed in again, e.g. a call delivered by push
     * when signing in again fails. Returns `false` if there is no such call.
     */
    fun endCallWaitingForSignIn(): Boolean {
        _callScreenRequest.value = null
        _acceptRequest.value = null
        val session = _activeSession.value ?: return false
        session.end()
        return true
    }

    /**
     * Signs in a user of the application and registers this device for incoming call pushes.
     * [accessToken] is required only if the application authenticates users with access tokens.
     */
    suspend fun authenticate(userId: String, accessToken: String?): User {
        val user = suspendCancellableCoroutine { continuation ->
            // [Calls] Authenticate the user. Calls can be made and received only after this succeeds.
            val params = AuthenticateParams(userId).setAccessToken(accessToken)
            SendBirdCall.authenticate(params) { user, e ->
                when {
                    user != null -> continuation.resume(user)
                    else -> continuation.resumeWithException(e ?: IllegalStateException("authenticate() failed"))
                }
            }
        }
        _isAuthenticated.value = true

        // Sign-in still succeeds without push: calls then ring only while the app is running.
        runCatching { registerPushToken(fetchFcmToken()) }
            .onFailure { Log.w(TAG, "Push token registration failed: ${it.message}") }
        return user
    }

    /** Unregisters this device from pushes and signs out the current user. */
    suspend fun deauthenticate() {
        PrefStore.pushToken?.let { token ->
            suspendCancellableCoroutine { continuation ->
                // [Calls] Stop receiving incoming call pushes for this user on this device.
                SendBirdCall.unregisterPushToken(token, PushTokenType.FCM_VOIP, CompletionHandler { e ->
                    if (e != null) Log.w(TAG, "unregisterPushToken() failed: ${e.message}")
                    continuation.resume(Unit)
                })
            }
            PrefStore.pushToken = null
        }
        suspendCancellableCoroutine { continuation ->
            // [Calls] Deauthenticate the user.
            SendBirdCall.deauthenticate { e ->
                if (e != null) Log.w(TAG, "deauthenticate() failed: ${e.message}")
                continuation.resume(Unit)
            }
        }
        _isAuthenticated.value = false
    }

    /**
     * Registers an FCM token so that the Sendbird server can deliver incoming calls through push notifications.
     * The application must have FCM credentials registered on Sendbird Dashboard.
     */
    suspend fun registerPushToken(token: String) {
        suspendCancellableCoroutine { continuation ->
            // [Calls] unique = false keeps the tokens of the user's other devices.
            SendBirdCall.registerPushToken(token, PushTokenType.FCM_VOIP, false) { e ->
                if (e != null) continuation.resumeWithException(e) else continuation.resume(Unit)
            }
        }
        PrefStore.pushToken = token
    }

    // The Calls SDK registers FCM registration tokens. Firebase Messaging 25.1+ deprecates them in favor of
    // Firebase Installation ID registration (FirebaseMessaging.register()), but the token API keeps working.
    @Suppress("DEPRECATION")
    private suspend fun fetchFcmToken(): String = suspendCancellableCoroutine { continuation ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            val token = task.result
            if (task.isSuccessful && token != null) {
                continuation.resume(token)
            } else {
                continuation.resumeWithException(task.exception ?: IllegalStateException("No FCM token"))
            }
        }
    }

    /**
     * Calls [calleeId]. Returns the session of the new call, or `null` if the call could not be created.
     *
     * For a video call, pass the [videoViews] of the call screen: until the callee answers,
     * the caller sees their own camera in the fullscreen view.
     */
    fun dial(
        calleeId: String,
        isVideoCall: Boolean,
        videoViews: CallVideoViews?,
        onDialFailed: (SendBirdException) -> Unit,
    ): DirectCallSession? {
        // [Calls] CallOptions sets the initial audio/video state and the views to render video into.
        val callOptions = CallOptions()
            .setAudioEnabled(true)
            .setVideoEnabled(isVideoCall)
        if (videoViews != null) {
            callOptions
                .setLocalVideoView(videoViews.fullscreen)
                .setRemoteVideoView(videoViews.small)
        }

        // [Calls] Dial. The returned DirectCall is used right away; the handler reports whether
        // the server accepted the request.
        val params = DialParams(calleeId)
            .setVideoCall(isVideoCall)
            .setCallOptions(callOptions)
        var session: DirectCallSession? = null
        val call = SendBirdCall.dial(params) { _, e ->
            if (e != null) {
                Log.e(TAG, "dial() failed: ${e.message}")
                // The SDK does not call onEnded() for a call that failed to dial, e.g. for an unknown user ID
                // or a call ended before the server accepted it. End the session here. The handler is always posted,
                // so `session` is already set.
                session?.onDialFailed()
                onDialFailed(e)
            }
        } ?: return null

        return DirectCallSession(call, DirectCallPhase.DIALING, calleeIdToDial = calleeId).also {
            session = it
            if (videoViews != null) it.onVideoViewsSet(videoViews)
            setActiveSession(it)
        }
    }

    /** Returns the session of [callId]: the active call, or a call the SDK knows such as one delivered by push. */
    fun findSession(callId: String): DirectCallSession? {
        _activeSession.value?.takeIf { it.callId == callId }?.let { return it }
        val call = SendBirdCall.getCall(callId) ?: return null // [Calls]
        if (call.isEnded) return null
        return DirectCallSession(call, DirectCallPhase.RINGING).also(::setActiveSession)
    }

    /** Builds the options used to answer a call. See [DirectCallSession.accept]. */
    internal fun acceptParams(isVideoCall: Boolean, videoViews: CallVideoViews?): AcceptParams {
        // [Calls] The callee sees the caller in the fullscreen view and themselves in the small view.
        val callOptions = CallOptions()
            .setAudioEnabled(true)
            .setVideoEnabled(isVideoCall)
        if (videoViews != null) {
            callOptions
                .setLocalVideoView(videoViews.small)
                .setRemoteVideoView(videoViews.fullscreen)
        }
        return AcceptParams().setCallOptions(callOptions)
    }

    /** Keeps [session] as the call in progress until it ends, with its notification shown by [CallService]. */
    private fun setActiveSession(session: DirectCallSession) {
        _activeSession.value = session
        CallService.start(appContext)
        scope.launch {
            session.state.first { it.phase == DirectCallPhase.ENDED }
            session.callLog?.let { _endedCallLogs.tryEmit(it) }
            session.close()
            session.callId?.let(::consumeAcceptRequest)
            if (_activeSession.value === session) _activeSession.value = null
        }
    }
}
