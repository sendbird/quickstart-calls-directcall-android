package com.sendbird.calls.quickstart.compose.ui.history

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.DirectCallLog
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.isOutgoing
import com.sendbird.calls.quickstart.compose.calls.remoteUser
import com.sendbird.calls.quickstart.compose.ui.call.endResultText
import com.sendbird.calls.quickstart.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.compose.ui.common.StateImageButton
import com.sendbird.calls.quickstart.compose.ui.theme.DividerColor
import com.sendbird.calls.quickstart.compose.ui.theme.TextHint
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary
import com.sendbird.calls.quickstart.compose.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryTab(
    onCall: (calleeId: String, isVideoCall: Boolean) -> Unit,
    viewModel: HistoryViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    // Load the next page when the last item becomes visible.
    val isAtEnd by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= 0 && lastVisible >= listState.layoutInfo.totalItemsCount - 1
        }
    }
    LaunchedEffect(isAtEnd) {
        if (isAtEnd) viewModel.loadMore()
    }

    // Errors are shown as a toast, as in directcall-kotlin.
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onErrorShown()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (uiState.callLogs.isNotEmpty()) {
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                items(uiState.callLogs, key = { it.callId ?: it.hashCode() }) { callLog ->
                    CallLogItem(callLog, onCall)
                }
            }
        } else if (uiState.isLoaded) {
            EmptyHistory(Modifier.align(Alignment.Center))
        }
        if (uiState.isLoading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center).size(76.dp))
        }
    }
}

@Composable
private fun EmptyHistory(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.icon_call_history_large), contentDescription = null)
        Text(
            text = stringResource(R.string.calls_no_call_history),
            color = TextHint,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 24.dp),
        )
    }
}

/** One call log: direction, profile image, nickname, user ID, end result, duration, date and call buttons. */
@Composable
private fun CallLogItem(
    callLog: DirectCallLog,
    onCall: (calleeId: String, isVideoCall: Boolean) -> Unit,
) {
    val user = callLog.remoteUser
    val userId = user?.userId.orEmpty()
    val directionIcon = when {
        callLog.isOutgoing && callLog.isVideoCall -> R.drawable.icon_call_video_outgoing_filled
        callLog.isOutgoing -> R.drawable.icon_call_voice_outgoing_filled
        callLog.isVideoCall -> R.drawable.icon_call_video_incoming_filled
        else -> R.drawable.icon_call_voice_incoming_filled
    }

    Box(Modifier.padding(start = 12.dp, top = 10.dp, end = 16.dp)) {
        Row {
            Row(
                modifier = Modifier.padding(top = 4.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(directionIcon), contentDescription = null)
                Spacer(Modifier.width(8.dp))
                ProfileImage(user?.profileUrl, Modifier.size(56.dp), placeholder = R.drawable.icon_avatar_light)
            }

            Column(
                Modifier
                    .weight(1f)
                    .padding(end = 4.dp, bottom = 10.dp)
            ) {
                Text(
                    text = user?.nickname?.takeIf { it.isNotEmpty() } ?: stringResource(R.string.calls_empty_nickname),
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.01).em,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
                Text(
                    text = stringResource(R.string.calls_user_id_format, userId),
                    color = TextHint,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Text(
                    text = endResultText(callLog.endResult) + stringResource(R.string.calls_and_character) +
                        formatDurationForHistory(callLog.duration),
                    color = TextHint,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }

            Column(
                Modifier
                    .width(120.dp)
                    .padding(top = 2.dp, end = 4.dp)
            ) {
                Text(
                    text = formatStartedAt(callLog.startedAt),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                )
                Row(Modifier.padding(start = 44.dp)) {
                    StateImageButton(
                        image = R.drawable.btn_call_video_tertiary,
                        pressedImage = R.drawable.btn_call_video_tertiary_pressed,
                        disabledImage = R.drawable.btn_call_video_tertiary_disabled,
                        contentDescription = stringResource(R.string.calls_video_call),
                        onClick = { onCall(userId, true) },
                        enabled = userId.isNotEmpty(),
                    )
                    Spacer(Modifier.width(12.dp))
                    StateImageButton(
                        image = R.drawable.btn_call_voice_tertiary,
                        pressedImage = R.drawable.btn_call_voice_tertiary_pressed,
                        disabledImage = R.drawable.btn_call_voice_tertiary_disabled,
                        contentDescription = stringResource(R.string.calls_voice_call),
                        onClick = { onCall(userId, false) },
                        enabled = userId.isNotEmpty(),
                    )
                }
            }
        }
        // The divider starts under the nickname.
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 96.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(DividerColor)
        )
    }
}

/** e.g. "1h 2m 3s", "2m 3s" or "3s". */
private fun formatDurationForHistory(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return when {
        hours > 0 -> "${hours}h ${minutes}m ${seconds}s"
        minutes > 0 -> "${minutes}m ${seconds}s"
        else -> "${seconds}s"
    }
}

/** e.g. "2020/08/20 9:41". */
private fun formatStartedAt(startedAt: Long): String =
    SimpleDateFormat("yyyy/MM/dd H:mm", Locale.getDefault()).format(Date(startedAt))
