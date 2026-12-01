package com.sendbird.calls.quickstart.compose.calls

import android.util.Log
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.ConnectionQualityMonitoringMode
import com.sendbird.calls.ConnectionQualityState
import com.sendbird.calls.DirectCall
import com.sendbird.calls.DirectCallEndResult
import com.sendbird.calls.DirectCallLog
import com.sendbird.calls.DirectCallUserRole
import com.sendbird.calls.handler.DirectCallListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Where a direct call is in its lifecycle, as shown on the call screen. */
enum class DirectCallPhase {
    /** The caller is waiting for the callee to answer. */
    DIALING,

    /** The callee has not answered the incoming call yet. */
    RINGING,

    /** The callee answered and the media connection is being set up. */
    ACCEPTING,

    /** Both users are connected. */
    CONNECTED,

    /** `end()` was requested and the SDK has not reported the end yet. */
    ENDING,

    /** The call has ended. See [DirectCallState.endResult]. */
    ENDED,
}

/** A snapshot of a [DirectCall] that the UI can render. */
data class DirectCallState(
    val phase: DirectCallPhase,
    val isVideoCall: Boolean,
    val remoteUserId: String,
    val remoteNickname: String?,
    val remoteProfileUrl: String?,
    val isLocalAudioEnabled: Boolean,
    val isLocalVideoEnabled: Boolean,
    val isRemoteAudioEnabled: Boolean,
    val isRemoteVideoEnabled: Boolean,
    val currentAudioDevice: AudioDevice?,
    val availableAudioDevices: Set<AudioDevice>,
    val connectionQuality: ConnectionQualityState,
    val endResult: DirectCallEndResult?,
) {
    val remoteDisplayName: String get() = remoteNickname?.takeIf { it.isNotBlank() } ?: remoteUserId
}

/**
 * Wraps one [DirectCall]: it turns the SDK's [DirectCallListener] events into [state] and
 * exposes the controls of the call (accept, end, mute, camera, audio device and video views).
 */
class DirectCallSession(
    private val call: DirectCall,
    initialPhase: DirectCallPhase,
    /** Used before the SDK knows the remote user, e.g. right after dialing. */
    private val calleeIdToDial: String? = null,
) {
    private val _state = MutableStateFlow(call.toState(initialPhase))
    val state: StateFlow<DirectCallState> = _state.asStateFlow()

    val callId: String? get() = call.callId

    /** The record of the call, available after it has ended. */
    val callLog: DirectCallLog? get() = call.callLog // [Calls]

    /** Elapsed time since the call was connected, in milliseconds. */
    val durationMs: Long get() = call.duration // [Calls]

    private val isCaller: Boolean get() = call.myRole == DirectCallUserRole.CALLER // [Calls]

    /** The video views that are currently set on the call, and whether they are in the caller-preview layout. */
    private var boundVideoViews: Pair<CallVideoViews, Boolean>? = null

    init {
        // [Calls] DirectCallListener reports what happens to the call.
        call.setListener(object : DirectCallListener() {
            override fun onConnected(call: DirectCall) = refresh(DirectCallPhase.CONNECTED)

            override fun onEnded(call: DirectCall) = refresh(DirectCallPhase.ENDED)

            override fun onRemoteAudioSettingsChanged(call: DirectCall) = refresh()

            override fun onRemoteVideoSettingsChanged(call: DirectCall) = refresh()

            override fun onLocalVideoSettingsChanged(call: DirectCall) = refresh()

            override fun onAudioDeviceChanged(
                call: DirectCall,
                currentAudioDevice: AudioDevice?,
                availableAudioDevices: MutableSet<AudioDevice>,
            ) = refresh()
        })

        // [Calls] Get notified when the network quality of the call changes.
        call.setConnectionQualityListener(ConnectionQualityMonitoringMode.CONNECTION_QUALITY_CHANGE) { metrics ->
            _state.update { it.copy(connectionQuality = metrics.connectionQualityState) }
        }
    }

    /** Answers the incoming call. Pass the [videoViews] of the call screen for a video call. */
    fun accept(videoViews: CallVideoViews?) {
        if (_state.value.phase != DirectCallPhase.RINGING) return
        refresh(DirectCallPhase.ACCEPTING)
        // [Calls] Accept the call with the initial audio/video state and the video views.
        call.accept(CallsManager.acceptParams(call.isVideoCall, videoViews))
        if (videoViews != null) onVideoViewsSet(videoViews)
    }

    /** Ends the call. This also declines an incoming call or cancels an outgoing call. */
    fun end() {
        val phase = _state.value.phase
        if (phase == DirectCallPhase.ENDING || phase == DirectCallPhase.ENDED) return
        if (call.isEnded) {
            refresh(DirectCallPhase.ENDED)
            return
        }
        refresh(DirectCallPhase.ENDING)
        // [Calls] onEnded() follows. For an outgoing call that the server has not accepted yet,
        // the dial handler reports an error instead. See CallsManager.dial().
        call.end()
    }

    /** Ends the session of an outgoing call that failed to dial. The SDK does not call onEnded() for it. */
    internal fun onDialFailed() = refresh(DirectCallPhase.ENDED)

    fun setMicrophoneEnabled(enabled: Boolean) {
        // [Calls] Mute or unmute the local microphone. The remote user gets onRemoteAudioSettingsChanged().
        if (enabled) call.unmuteMicrophone() else call.muteMicrophone()
        refresh()
    }

    fun setVideoEnabled(enabled: Boolean) {
        // [Calls] Start or stop sending the local camera. The remote user gets onRemoteVideoSettingsChanged().
        if (enabled) call.startVideo() else call.stopVideo()
        refresh()
    }

    fun switchCamera() {
        // [Calls] Switch between the front and back cameras.
        call.switchCamera { e -> if (e != null) Log.w(TAG, "switchCamera() failed: ${e.message}") }
    }

    /** Routes the call audio to [device], or to [fallback] if [device] is not available. */
    fun selectAudioDevice(device: AudioDevice, fallback: AudioDevice? = null) {
        // [Calls] Route the call audio to the earpiece, speaker, wired headset or Bluetooth.
        call.selectAudioDevice(device) { e ->
            if (e != null) {
                Log.w(TAG, "selectAudioDevice($device) failed: ${e.message}")
                if (fallback != null) {
                    selectAudioDevice(fallback)
                    return@selectAudioDevice
                }
            }
            refresh()
        }
    }

    /**
     * Sets the video views of the call screen on the call. Call this when the views are (re)created,
     * e.g. after the activity was recreated, and when the call gets connected.
     *
     * Layout: until the callee answers, the caller sees their own camera in the fullscreen view.
     * In every other case the remote video is in the fullscreen view and the local video in the small one.
     */
    fun bindVideoViews(videoViews: CallVideoViews) {
        val callerPreview = isCaller && _state.value.phase == DirectCallPhase.DIALING
        if (boundVideoViews == videoViews to callerPreview) return // Already set as needed.

        // [Calls] Setting a view that is already used by the other side moves it instead of re-creating it.
        if (callerPreview) {
            call.setLocalVideoView(videoViews.fullscreen)
            call.setRemoteVideoView(videoViews.small)
        } else {
            call.setLocalVideoView(videoViews.small)
            call.setRemoteVideoView(videoViews.fullscreen)
        }
        boundVideoViews = videoViews to callerPreview
    }

    /** Stops rendering into [videoViews] and lets the SDK release them. Call this when the views leave the screen. */
    fun unbindVideoViews(videoViews: CallVideoViews) {
        if (boundVideoViews?.first !== videoViews) return // Newer views are already set.
        // [Calls] Passing null stops rendering and releases the view that was set before.
        call.setLocalVideoView(null)
        call.setRemoteVideoView(null)
        boundVideoViews = null
    }

    /** Records views that were passed to the SDK through CallOptions (dial or accept). */
    internal fun onVideoViewsSet(videoViews: CallVideoViews) {
        boundVideoViews = videoViews to (isCaller && _state.value.phase == DirectCallPhase.DIALING)
    }

    /** Stops listening to the call. */
    fun close() {
        call.setListener(null) // [Calls]
        call.removeConnectionQualityListener() // [Calls]
    }

    private fun refresh(phase: DirectCallPhase = _state.value.phase) {
        _state.value = call.toState(phase).copy(
            connectionQuality = _state.value.connectionQuality,
        )
    }

    private fun DirectCall.toState(phase: DirectCallPhase) = DirectCallState(
        phase = phase,
        isVideoCall = isVideoCall,
        remoteUserId = remoteUser?.userId ?: calleeIdToDial.orEmpty(),
        remoteNickname = remoteUser?.nickname,
        remoteProfileUrl = remoteUser?.profileUrl,
        isLocalAudioEnabled = isLocalAudioEnabled,
        isLocalVideoEnabled = isLocalVideoEnabled,
        isRemoteAudioEnabled = isRemoteAudioEnabled,
        isRemoteVideoEnabled = isRemoteVideoEnabled,
        currentAudioDevice = currentAudioDevice,
        availableAudioDevices = availableAudioDevices,
        connectionQuality = ConnectionQualityState.UNAVAILABLE,
        endResult = if (phase == DirectCallPhase.ENDED) endResult else null,
    )
}
