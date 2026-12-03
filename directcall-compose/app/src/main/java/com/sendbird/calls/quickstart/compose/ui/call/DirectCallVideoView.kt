package com.sendbird.calls.quickstart.compose.ui.call

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.sendbird.calls.SendBirdVideoView

/**
 * Shows a [SendBirdVideoView] in Compose.
 *
 * The view is created once per call screen (see `CallVideoViews`) and set on the call by the SDK, so this
 * composable only places it on screen and shows or hides it. It does not release the view itself: the SDK releases
 * a view when `DirectCall.setLocalVideoView(null)` / `setRemoteVideoView(null)` is called
 * (see `DirectCallSession.unbindVideoViews`).
 */
@Composable
fun DirectCallVideoView(
    videoView: SendBirdVideoView,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { videoView },
        update = { it.visibility = if (visible) View.VISIBLE else View.GONE },
        modifier = modifier,
    )
}
