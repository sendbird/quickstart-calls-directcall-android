package com.sendbird.calls.quickstart.compose.ui.common

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.sendbird.calls.quickstart.compose.R

/**
 * Runtime permissions needed for calls.
 * RECORD_AUDIO is required for every call and CAMERA for video calls.
 * BLUETOOTH_CONNECT lets the SDK route audio to Bluetooth headsets on Android 12 or higher.
 */
object CallPermissions {
    fun required(isVideoCall: Boolean): List<String> = buildList {
        add(Manifest.permission.RECORD_AUDIO)
        if (isVideoCall) add(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(Manifest.permission.BLUETOOTH_CONNECT)
    }

    /** RECORD_AUDIO and, for a video call, CAMERA. A call cannot work without them. */
    fun mandatory(isVideoCall: Boolean): List<String> = buildList {
        add(Manifest.permission.RECORD_AUDIO)
        if (isVideoCall) add(Manifest.permission.CAMERA)
    }

    fun hasMandatory(context: Context, isVideoCall: Boolean): Boolean =
        mandatory(isVideoCall).all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
}

/**
 * Returns a function that starts a call after making sure the call permissions are granted.
 * [onCall] runs right away if they are, or after the user grants them.
 */
@Composable
fun rememberCallStarter(onCall: (calleeId: String, isVideoCall: Boolean) -> Unit): (String, Boolean) -> Unit {
    val context = LocalContext.current
    val currentOnCall by rememberUpdatedState(onCall)
    var pending by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val (calleeId, isVideoCall) = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (CallPermissions.hasMandatory(context, isVideoCall)) {
            currentOnCall(calleeId, isVideoCall)
        } else {
            Toast.makeText(context, R.string.calls_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }
    return remember(launcher) {
        { calleeId, isVideoCall ->
            if (CallPermissions.hasMandatory(context, isVideoCall)) {
                currentOnCall(calleeId, isVideoCall)
            } else {
                pending = calleeId to isVideoCall
                launcher.launch(CallPermissions.required(isVideoCall).toTypedArray())
            }
        }
    }
}

/**
 * Asks once for every permission the sample uses when the main screen opens, as directcall-kotlin does:
 * the call permissions and, on Android 13 or higher, the notification permission for incoming calls.
 */
@Composable
fun RequestPermissionsOnce() {
    var asked by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        if (results.values.any { !it }) {
            Toast.makeText(context, R.string.calls_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(Unit) {
        if (asked) return@LaunchedEffect
        asked = true
        val permissions = buildList {
            addAll(CallPermissions.required(isVideoCall = true))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val denied = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (denied.isNotEmpty()) launcher.launch(denied.toTypedArray())
    }
}
