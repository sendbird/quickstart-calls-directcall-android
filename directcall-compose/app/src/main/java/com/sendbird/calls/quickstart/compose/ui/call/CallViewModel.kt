package com.sendbird.calls.quickstart.compose.ui.call

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.quickstart.compose.calls.CallVideoViews
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.calls.DirectCallPhase
import com.sendbird.calls.quickstart.compose.calls.DirectCallSession
import com.sendbird.calls.quickstart.compose.ui.navigation.CallRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** How long the end result stays on screen before the call screen closes. */
private const val ENDED_SCREEN_DELAY_MS = 1_000L

class CallViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val route = savedStateHandle.toRoute<CallRoute>()

    // The call itself is kept by CallsManager, so it continues when this screen is closed.
    private var session: DirectCallSession? = route.callId?.let { CallsManager.findSession(it) }
    private var isStarted = false
    private var isVideoStoppedInBackground = false

    /**
     * Whether Accept was tapped in the notification of this call. The screen then answers it.
     * This is not a route argument: opening the screen again for the same call reuses this ViewModel.
     */
    val isAcceptRequested: StateFlow<Boolean> = CallsManager.acceptRequest
        .map { it != null && it == route.callId }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _uiState = MutableStateFlow(CallUiState(call = session?.state?.value))
    val uiState: StateFlow<CallUiState> = _uiState.asStateFlow()

    /** Whether the screen needs video views. Known before the call starts. */
    val isVideoCall: Boolean = session?.state?.value?.isVideoCall ?: route.isVideoCall

    init {
        if (route.callId != null && session == null) finish() // The incoming call is already gone.
        session?.let(::observe)
    }

    /**
     * Called when the screen has created its video views (`null` for a voice call), and again when the call
     * gets connected. The first call starts an outgoing call; later calls set the views on the call.
     */
    fun onVideoViewsReady(videoViews: CallVideoViews?) {
        if (!isStarted) {
            isStarted = true
            if (route.calleeId != null) dial(route.calleeId, videoViews)
        }
        val session = session ?: return
        if (videoViews != null) session.bindVideoViews(videoViews)
    }

    /** Called when the video views leave the screen, e.g. when the activity is recreated. */
    fun onVideoViewsDisposed(videoViews: CallVideoViews) {
        session?.unbindVideoViews(videoViews)
    }

    fun accept(videoViews: CallVideoViews?) {
        route.callId?.let(CallsManager::consumeAcceptRequest)
        session?.accept(videoViews)
    }

    fun end() {
        session?.end() ?: finish()
    }

    fun setMicrophoneEnabled(enabled: Boolean) {
        session?.setMicrophoneEnabled(enabled)
    }

    fun setVideoEnabled(enabled: Boolean) {
        session?.setVideoEnabled(enabled)
    }

    fun switchCamera() {
        session?.switchCamera()
    }

    fun selectAudioDevice(device: AudioDevice, fallback: AudioDevice?) {
        session?.selectAudioDevice(device, fallback)
    }

    /** Stops sending video while the app is in the background, as the camera is not available then. */
    fun onStop() {
        val state = session?.state?.value ?: return
        if (state.isVideoCall && state.isLocalVideoEnabled && state.phase.isActive()) {
            session?.setVideoEnabled(false)
            isVideoStoppedInBackground = true
        }
    }

    fun onStart() {
        if (!isVideoStoppedInBackground) return
        isVideoStoppedInBackground = false
        if (session?.state?.value?.phase?.isActive() == true) session?.setVideoEnabled(true)
    }

    private fun dial(calleeId: String, videoViews: CallVideoViews?) {
        val newSession = CallsManager.dial(calleeId, isVideoCall, videoViews) { e ->
            _uiState.update { it.copy(errorMessage = e.message) }
            finish()
        }
        if (newSession == null) {
            finish()
            return
        }
        session = newSession
        observe(newSession)
    }

    private fun observe(session: DirectCallSession) {
        viewModelScope.launch {
            session.state.collect { callState -> _uiState.update { it.copy(call = callState) } }
        }
        // Update the call duration every second while connected.
        viewModelScope.launch {
            session.state
                .map { it.phase == DirectCallPhase.CONNECTED }
                .distinctUntilChanged()
                .collectLatest { isConnected ->
                    while (isConnected) {
                        _uiState.update { it.copy(durationMs = session.durationMs) }
                        delay(1_000)
                    }
                }
        }
        viewModelScope.launch {
            session.state.first { it.phase == DirectCallPhase.ENDED }
            finish()
        }
    }

    /** Shows the end result for a moment and then closes the screen. */
    private fun finish() {
        viewModelScope.launch {
            delay(ENDED_SCREEN_DELAY_MS)
            _uiState.update { it.copy(isFinished = true) }
        }
    }

    private fun DirectCallPhase.isActive() =
        this == DirectCallPhase.DIALING || this == DirectCallPhase.ACCEPTING || this == DirectCallPhase.CONNECTED
}
