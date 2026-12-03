package com.sendbird.calls.quickstart.compose.ui.common

import android.app.Activity
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

/** Shows the activity over the lock screen and turns the screen on while this composable is on screen. */
@Composable
fun ShowOverLockScreen() {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        activity.setShowOverLockScreen(true)
        onDispose { activity.setShowOverLockScreen(false) }
    }
}

private fun Activity.setShowOverLockScreen(show: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        setShowWhenLocked(show)
        setTurnScreenOn(show)
    } else {
        @Suppress("DEPRECATION")
        val flags = WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        if (show) window.addFlags(flags) else window.clearFlags(flags)
    }
}
