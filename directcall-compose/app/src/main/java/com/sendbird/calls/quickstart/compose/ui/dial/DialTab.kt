package com.sendbird.calls.quickstart.compose.ui.dial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.ui.common.SampleTextField
import com.sendbird.calls.quickstart.compose.ui.common.StateImageButton
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary

@Composable
fun DialTab(
    onCall: (calleeId: String, isVideoCall: Boolean) -> Unit,
    viewModel: DialViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DialContent(
        uiState = uiState,
        onCalleeIdChange = viewModel::onCalleeIdChange,
        onCall = { isVideoCall ->
            viewModel.onCall()
            onCall(uiState.calleeId, isVideoCall)
        },
    )
}

@Composable
private fun DialContent(
    uiState: DialUiState,
    onCalleeIdChange: (String) -> Unit,
    onCall: (isVideoCall: Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.calls_make_a_call),
            color = TextPrimary,
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(32.dp))
        SampleTextField(uiState.calleeId, onCalleeIdChange, stringResource(R.string.calls_user_id))
        Spacer(Modifier.height(32.dp))
        Row(Modifier.align(Alignment.CenterHorizontally)) {
            StateImageButton(
                image = R.drawable.btn_call_video,
                pressedImage = R.drawable.btn_call_video_pressed,
                disabledImage = R.drawable.btn_call_video_disabled,
                contentDescription = stringResource(R.string.calls_video_call),
                onClick = { onCall(true) },
                enabled = uiState.canCall,
                modifier = Modifier.size(64.dp),
            )
            Spacer(Modifier.width(32.dp))
            StateImageButton(
                image = R.drawable.btn_call_voice,
                pressedImage = R.drawable.btn_call_voice_pressed,
                disabledImage = R.drawable.btn_call_voice_disabled,
                contentDescription = stringResource(R.string.calls_voice_call),
                onClick = { onCall(false) },
                enabled = uiState.canCall,
                modifier = Modifier.size(64.dp),
            )
        }
    }
}

@Preview
@Composable
private fun DialPreview() {
    DialContent(
        uiState = DialUiState(calleeId = "bob"),
        onCalleeIdChange = {},
        onCall = {},
    )
}
