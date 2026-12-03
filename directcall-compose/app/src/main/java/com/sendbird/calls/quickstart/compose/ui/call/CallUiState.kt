package com.sendbird.calls.quickstart.compose.ui.call

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sendbird.calls.DirectCallEndResult
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.DirectCallState

data class CallUiState(
    /** `null` until the call is created. */
    val call: DirectCallState? = null,
    val durationMs: Long = 0,
    /** Why the call could not be made. Shown as a toast. */
    val errorMessage: String? = null,
    /** The screen should close. */
    val isFinished: Boolean = false,
)

/** The text for how a call ended, e.g. "Declined". */
@Composable
fun endResultText(endResult: DirectCallEndResult?): String = when (endResult) {
    DirectCallEndResult.NO_ANSWER -> stringResource(R.string.calls_end_result_no_answer)
    DirectCallEndResult.CANCELED -> stringResource(R.string.calls_end_result_canceled)
    DirectCallEndResult.DECLINED -> stringResource(R.string.calls_end_result_declined)
    DirectCallEndResult.COMPLETED -> stringResource(R.string.calls_end_result_completed)
    DirectCallEndResult.TIMED_OUT -> stringResource(R.string.calls_end_result_timed_out)
    DirectCallEndResult.CONNECTION_LOST -> stringResource(R.string.calls_end_result_connection_lost)
    DirectCallEndResult.UNKNOWN -> stringResource(R.string.calls_end_result_unknown)
    DirectCallEndResult.DIAL_FAILED -> stringResource(R.string.calls_end_result_dial_failed)
    DirectCallEndResult.ACCEPT_FAILED -> stringResource(R.string.calls_end_result_accept_failed)
    DirectCallEndResult.OTHER_DEVICE_ACCEPTED -> stringResource(R.string.calls_end_result_other_device_accepted)
    else -> ""
}

/** Formats a call duration as `m:ss` or `h:mm:ss`. */
fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}
