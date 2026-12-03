package com.sendbird.calls.quickstart.compose.calls

import android.content.Context
import com.sendbird.calls.SendBirdVideoView
import com.sendbird.calls.quickstart.compose.R
import org.webrtc.RendererCommon

/**
 * The two video views of a video call screen.
 *
 * [SendBirdVideoView] is an Android View, so the Compose UI shows it with `AndroidView`.
 * The SDK decides when to initialize and release each view:
 * - `DirectCall.setLocalVideoView(view)` / `setRemoteVideoView(view)` initializes the view and starts rendering.
 * - Passing `null` stops rendering and releases the view that was set before.
 */
class CallVideoViews(context: Context) {
    /** The large view that fills the screen. */
    val fullscreen: SendBirdVideoView = SendBirdVideoView(context).apply {
        setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FIT)
        setZOrderMediaOverlay(false)
        setEnableHardwareScaler(true)
    }

    /** The small picture-in-picture view on top of [fullscreen]. */
    val small: SendBirdVideoView = SendBirdVideoView(context).apply {
        setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FIT)
        setZOrderMediaOverlay(true) // Draw above the fullscreen SurfaceView.
        setEnableHardwareScaler(true)
        setBackgroundResource(R.drawable.calls_frame)
    }
}
