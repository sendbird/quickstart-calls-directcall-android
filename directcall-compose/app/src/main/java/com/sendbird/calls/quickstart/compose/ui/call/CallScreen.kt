package com.sendbird.calls.quickstart.compose.ui.call

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.ConnectionQualityState
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.CallVideoViews
import com.sendbird.calls.quickstart.compose.calls.DirectCallPhase
import com.sendbird.calls.quickstart.compose.calls.DirectCallState
import com.sendbird.calls.quickstart.compose.ui.common.CallPermissions
import com.sendbird.calls.quickstart.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.compose.ui.common.ShowOverLockScreen
import com.sendbird.calls.quickstart.compose.ui.common.StateImageButton
import com.sendbird.calls.quickstart.compose.ui.theme.CallBackground
import com.sendbird.calls.quickstart.compose.ui.theme.ColorAverage
import com.sendbird.calls.quickstart.compose.ui.theme.ColorExcellent
import com.sendbird.calls.quickstart.compose.ui.theme.ColorPoor
import com.sendbird.calls.quickstart.compose.ui.theme.TextOnCall

@Composable
fun CallScreen(
    onFinished: () -> Unit,
    viewModel: CallViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isVideoCall = viewModel.isVideoCall

    // The video views live as long as this screen. A voice call has none.
    val videoViews = remember(isVideoCall) { if (isVideoCall) CallVideoViews(context) else null }
    val isConnected = uiState.call?.phase == DirectCallPhase.CONNECTED
    LaunchedEffect(videoViews, isConnected) {
        viewModel.onVideoViewsReady(videoViews)
    }
    DisposableEffect(videoViews) {
        onDispose { videoViews?.let(viewModel::onVideoViewsDisposed) }
    }

    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) onFinished()
    }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    // A call is ended with the end button, not with the back button.
    BackHandler(enabled = !uiState.isFinished) {}

    // An incoming call opens this screen from the notification, also when the device is locked.
    ShowOverLockScreen()
    // Like directcall-kotlin, the incoming call screen keeps the navigation bar and the other call screens hide it.
    HideNavigationBar(enabled = uiState.call?.phase != DirectCallPhase.RINGING)

    // Keep the screen on during the call.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onStop() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onStart() }

    // Ask for the permissions before answering if they have not been granted yet.
    val acceptPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        if (CallPermissions.hasMandatory(context, isVideoCall)) {
            viewModel.accept(videoViews)
        } else {
            Toast.makeText(context, R.string.calls_permission_denied, Toast.LENGTH_SHORT).show()
            viewModel.end()
        }
    }
    val onAccept: () -> Unit = {
        if (CallPermissions.hasMandatory(context, isVideoCall)) {
            viewModel.accept(videoViews)
        } else {
            acceptPermissionLauncher.launch(CallPermissions.required(isVideoCall).toTypedArray())
        }
    }
    // Accept was tapped in the notification, before or after this screen was opened.
    val isAcceptRequested by viewModel.isAcceptRequested.collectAsStateWithLifecycle()
    LaunchedEffect(isAcceptRequested) {
        if (isAcceptRequested) onAccept()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(CallBackground)
    ) {
        val call = uiState.call
        if (videoViews != null) {
            VideoViews(call?.phase ?: DirectCallPhase.DIALING, videoViews)
        }
        CallOverlay(
            call = call,
            durationMs = uiState.durationMs,
            onAccept = onAccept,
            onEnd = viewModel::end,
            onMicrophoneEnabledChange = viewModel::setMicrophoneEnabled,
            onVideoEnabledChange = viewModel::setVideoEnabled,
            onSwitchCamera = viewModel::switchCamera,
            onSelectAudioDevice = viewModel::selectAudioDevice,
        )
    }
}

/**
 * The video of a video call. Until the callee answers, the caller sees their own camera in the fullscreen view.
 * While connected, the remote video fills the screen and the local video is in the small view at the top left.
 * The views stay on screen and are only hidden, so that they keep rendering into the same surfaces.
 */
@Composable
private fun BoxScope.VideoViews(phase: DirectCallPhase, videoViews: CallVideoViews) {
    DirectCallVideoView(
        videoView = videoViews.fullscreen,
        visible = phase == DirectCallPhase.DIALING || phase == DirectCallPhase.CONNECTED,
        modifier = Modifier.fillMaxSize(),
    )
    if (phase == DirectCallPhase.DIALING) ConnectingGradient()
    DirectCallVideoView(
        videoView = videoViews.small,
        visible = phase == DirectCallPhase.CONNECTED,
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(start = 16.dp, top = 16.dp)
            .size(width = 96.dp, height = 160.dp),
    )
}

/** Darkens the bottom of the screen so that the buttons stand out. */
@Composable
private fun ConnectingGradient() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x80000000))))
    )
}

/** Everything drawn on top of the video: the network quality, the remote user, the status and the buttons. */
@Composable
private fun CallOverlay(
    call: DirectCallState?,
    durationMs: Long,
    onAccept: () -> Unit,
    onEnd: () -> Unit,
    onMicrophoneEnabledChange: (Boolean) -> Unit,
    onVideoEnabledChange: (Boolean) -> Unit,
    onSwitchCamera: () -> Unit,
    onSelectAudioDevice: (device: AudioDevice, fallback: AudioDevice?) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        if (call?.phase == DirectCallPhase.RINGING) ConnectingGradient()

        val showsVideo = call != null && call.isVideoCall &&
            (call.phase == DirectCallPhase.DIALING || call.phase == DirectCallPhase.CONNECTED)
        if (showsVideo) {
            StateImageButton(
                image = R.drawable.btn_camera_flip_and,
                contentDescription = stringResource(R.string.calls_switch_camera),
                onClick = onSwitchCamera,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp, end = 24.dp),
            )
        }

        if (call != null) {
            NetworkIndicator(call.connectionQuality, Modifier.align(Alignment.TopCenter).padding(top = 16.dp))
        }

        // A connected video call shows the remote video instead of the remote user's information.
        val isConnectedVideoCall = call != null && call.isVideoCall && call.phase == DirectCallPhase.CONNECTED
        if (!isConnectedVideoCall) {
            RemoteUserInfo(
                name = call?.remoteDisplayName.orEmpty(),
                profileUrl = call?.remoteProfileUrl,
                // The profile image is hidden while dialing.
                showsProfile = call?.phase != DirectCallPhase.DIALING,
                status = statusText(call, durationMs),
                modifier = Modifier.padding(start = 24.dp, top = 64.dp, end = 24.dp),
            )
        }

        if (call != null && call.phase == DirectCallPhase.CONNECTED && !call.isRemoteAudioEnabled) {
            RemoteMuted(call.remoteDisplayName, Modifier.align(Alignment.Center))
        }

        if (call != null) {
            CallControls(
                call = call,
                onAccept = onAccept,
                onEnd = onEnd,
                onMicrophoneEnabledChange = onMicrophoneEnabledChange,
                onVideoEnabledChange = onVideoEnabledChange,
                onSelectAudioDevice = onSelectAudioDevice,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun statusText(call: DirectCallState?, durationMs: Long): String {
    call ?: return ""
    return when (call.phase) {
        DirectCallPhase.DIALING ->
            stringResource(if (call.isVideoCall) R.string.calls_video_calling else R.string.calls_calling)
        DirectCallPhase.RINGING ->
            stringResource(if (call.isVideoCall) R.string.calls_incoming_video_call else R.string.calls_incoming_voice_call)
        DirectCallPhase.ACCEPTING -> stringResource(R.string.calls_connecting_call)
        DirectCallPhase.CONNECTED -> formatDuration(durationMs)
        DirectCallPhase.ENDING ->
            stringResource(if (call.isVideoCall) R.string.calls_ending_video_call else R.string.calls_ending_voice_call)
        DirectCallPhase.ENDED -> endResultText(call.endResult)
    }
}

@Composable
private fun RemoteUserInfo(
    name: String,
    profileUrl: String?,
    showsProfile: Boolean,
    status: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (showsProfile) {
            ProfileImage(profileUrl, Modifier.size(80.dp))
            Spacer(Modifier.height(24.dp))
        }
        Text(
            text = name,
            color = TextOnCall,
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        )
        Text(
            text = status,
            color = TextOnCall,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Shown in the middle of the screen while the remote user's microphone is muted. */
@Composable
private fun RemoteMuted(name: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.icon_audio_off), contentDescription = null, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.calls_muted_this_call, name),
            color = TextOnCall,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Shows the network quality reported by the SDK's connection quality listener. */
@Composable
private fun NetworkIndicator(quality: ConnectionQualityState, modifier: Modifier = Modifier) {
    val (label, color) = when (quality) {
        ConnectionQualityState.UNAVAILABLE -> return
        ConnectionQualityState.POOR, ConnectionQualityState.FAIR -> R.string.calls_network_indicator_state_poor to ColorPoor
        ConnectionQualityState.AVERAGE -> R.string.calls_network_indicator_state_average to ColorAverage
        ConnectionQualityState.GOOD, ConnectionQualityState.EXCELLENT ->
            R.string.calls_network_indicator_state_excellent to ColorExcellent
    }
    Row(
        modifier = modifier
            .background(Color(0x52000000), RoundedCornerShape(4.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.icon_network),
            contentDescription = null,
            colorFilter = ColorFilter.tint(color),
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(stringResource(label), color = Color(0xE0FFFFFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

/** Hides the navigation bar while [enabled]. Swiping from the edge shows it for a moment. */
@Composable
private fun HideNavigationBar(enabled: Boolean) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    DisposableEffect(window, view, enabled) {
        val controller = WindowCompat.getInsetsController(window, view)
        if (enabled) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        }
        onDispose { if (enabled) controller.show(WindowInsetsCompat.Type.navigationBars()) }
    }
}

@Preview
@Composable
private fun VoiceCallPreview() {
    Box(
        Modifier
            .fillMaxSize()
            .background(CallBackground)
    ) {
        CallOverlay(
            call = DirectCallState(
                phase = DirectCallPhase.CONNECTED,
                isVideoCall = false,
                remoteUserId = "bob",
                remoteNickname = "Bob",
                remoteProfileUrl = null,
                isLocalAudioEnabled = true,
                isLocalVideoEnabled = false,
                isRemoteAudioEnabled = false,
                isRemoteVideoEnabled = false,
                currentAudioDevice = AudioDevice.EARPIECE,
                availableAudioDevices = setOf(AudioDevice.EARPIECE, AudioDevice.SPEAKERPHONE),
                connectionQuality = ConnectionQualityState.GOOD,
                endResult = null,
            ),
            durationMs = 83_000,
            onAccept = {},
            onEnd = {},
            onMicrophoneEnabledChange = {},
            onVideoEnabledChange = {},
            onSwitchCamera = {},
            onSelectAudioDevice = { _, _ -> },
        )
    }
}
